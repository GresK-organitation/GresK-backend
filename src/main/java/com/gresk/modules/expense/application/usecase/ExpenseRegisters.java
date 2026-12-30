package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.contract.api.PerformanceFeeApi;
import com.gresk.modules.contract.api.PerformanceFeeView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.model.valueobject.Production;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.modules.expense.domain.service.ExpenseCalculator;
import com.gresk.modules.finance.api.ContractPaymentsApi;
import com.gresk.modules.finance.api.ContractPaymentsView;
import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.api.InvoicedIncomeApi;
import com.gresk.modules.show.api.ShowFinancesApi;
import com.gresk.modules.show.api.ShowFinancesView;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Monta el registro de gastos de una producción con lo apuntado aquí y lo que saben los demás módulos. */
@Component
@RequiredArgsConstructor
class ExpenseRegisters {

    private static final String DEFAULT_CURRENCY = "EUR";

    private final ExpenseRepository expenses;
    private final ShowFinancesApi shows;
    private final EventApi events;
    private final TicketApi tickets;
    private final PerformanceFeeApi fees;
    private final ContractPaymentsApi payments;
    private final InvoicedIncomeApi invoices;

    /** @throws ExpenseNotFoundException si la producción no existe o es de otra promotora */
    @Transactional(readOnly = true)
    public ExpenseRegister get(UUID showId, UUID promoterId) {
        ShowFinancesView show = shows.find(showId, promoterId).orElseThrow(() -> new ExpenseNotFoundException("No encontramos esa producción."));
        return build(List.of(show), fees.findByShow(showId, show.eventId(), promoterId), expenses.findByShow(showId, PromoterId.of(promoterId)),
                promoterId).getFirst();
    }

    /** Igual que {@link #get}, pero nadie más puede cambiar esos gastos hasta que acabe la transacción: dos clics en «pagar» no pagan dos veces. */
    @Transactional
    public ExpenseRegister lock(UUID showId, UUID promoterId) {
        shows.lock(showId, promoterId);
        return get(showId, promoterId);
    }

    @Transactional(readOnly = true)
    public List<ExpenseRegister> findAll(UUID promoterId) {
        return build(shows.findAll(promoterId), fees.findAll(promoterId), expenses.findByPromoter(PromoterId.of(promoterId)), promoterId);
    }

    private List<ExpenseRegister> build(List<ShowFinancesView> productions, List<PerformanceFeeView> contracts, List<Expense> recorded, UUID promoterId) {
        if (productions.isEmpty()) return List.of();
        LocalDate today = ExpenseCalendar.today();
        Set<UUID> eventIds = productions.stream().map(ShowFinancesView::eventId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<UUID, EventView> onSale = events.findAll(eventIds);
        Map<UUID, TicketSalesView> sales = tickets.getSales(eventIds);
        Map<UUID, List<InvoicedIncome>> invoiced = invoices.findByEvents(eventIds, promoterId).stream()
                .collect(Collectors.groupingBy(InvoicedIncome::eventId));
        Map<UUID, ContractPaymentsView> paid = payments.findByContracts(contracts.stream().map(PerformanceFeeView::contractId).toList(), promoterId);
        Map<UUID, ArtistFeeExtras> extras = expenses.findExtras(PromoterId.of(promoterId));
        Map<String, String> ibans = expenses.findLatestIbans(PromoterId.of(promoterId));
        Map<UUID, List<Expense>> byShow = recorded.stream().collect(Collectors.groupingBy(Expense::getShowId));

        return productions.stream().map(show -> {
            Production production = toProduction(show, onSale.get(show.eventId()), sales.getOrDefault(show.eventId(), TicketSalesView.NONE),
                    invoiced.getOrDefault(show.eventId(), List.of()));
            Stream<ExpenseLine> artists = contracts.stream().filter(contract -> isFor(contract, show))
                    .map(contract -> toFee(contract, show.id(), paid.getOrDefault(contract.contractId(), ContractPaymentsView.NONE)))
                    .map(fee -> ExpenseCalculator.line(fee, extras.get(fee.contractId()), iban(ibans, fee.artistName()), today));
            Stream<ExpenseLine> others = byShow.getOrDefault(show.id(), List.of()).stream()
                    .map(expense -> ExpenseCalculator.line(expense, production, iban(ibans, expense.getDetails().beneficiary()), today));
            return ExpenseRegister.of(production, Stream.concat(artists, others).toList());
        }).toList();
    }

    /** El contrato que no apunta a ninguna producción es de la que vende su evento. */
    private static boolean isFor(PerformanceFeeView contract, ShowFinancesView show) {
        if (contract.showId() != null) return contract.showId().equals(show.id());
        return contract.eventId() != null && contract.eventId().equals(show.eventId());
    }

    private static Production toProduction(ShowFinancesView show, EventView event, TicketSalesView sales, List<InvoicedIncome> invoiced) {
        String currency = event == null || event.currency() == null ? DEFAULT_CURRENCY : event.currency();
        BigDecimal otherIncome = invoiced.stream().filter(income -> income.currency().equals(currency)).map(InvoicedIncome::amount)
                .findFirst().orElse(BigDecimal.ZERO);
        ShowFinancesView.Closing closing = show.closing();
        return new Production(show.id(), show.name(), show.status(), show.date(), show.eventId(), sales.sold(), sales.used(),
                sales.gross(event == null ? null : event.price()), event == null ? BigDecimal.ZERO : event.ticketVatRate(),
                otherIncome, currency,
                closing == null ? null : new Production.Closing(closing.attendance(), closing.revenue(), closing.costs(), closing.net(), closing.closedAt()));
    }

    private static ArtistFee toFee(PerformanceFeeView contract, UUID showId, ContractPaymentsView payments) {
        ContractPaymentsView.Settlement settlement = payments.settlement();
        return new ArtistFee(contract.contractId(), showId, contract.referenceNumber(), contract.status(), contract.signed(), contract.artistName(),
                contract.fee(), contract.withholdingType(), contract.withholdingRate(), contract.hasSignedPdf(),
                settlement == null ? null : new ArtistFee.Settlement(settlement.id(), settlement.status(), settlement.dealType(), settlement.netBoxOffice(),
                        settlement.guaranteed(), settlement.percentage(), settlement.payable()),
                payments.installments().stream().map(installment -> new ArtistFee.Installment(installment.id(), installment.purpose(),
                        installment.description(), installment.amount(), installment.dueDate(), installment.status(), installment.paidDate(),
                        installment.withheld())).toList());
    }

    private static String iban(Map<String, String> ibans, String beneficiary) {
        return beneficiary == null ? null : ibans.get(beneficiary.toLowerCase(Locale.ROOT));
    }
}
