package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.InvoicedIncomeApi;
import com.gresk.modules.finance.api.ProductionAccounts;
import com.gresk.modules.finance.api.ProductionCostProvider;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.ClosingFigures;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.domain.service.ProfitAndLossCalculator;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** La taquilla y los costes de un concierto, juntando lo que saben los módulos de entradas y de gastos con el presupuesto y las facturas. */
@Component
@RequiredArgsConstructor
class EventEconomics {

    private final TicketApi tickets;
    private final ProductionCostProvider expenses;
    private final EventFinancialPlanRepository plans;
    private final InvoicedIncomeApi invoices;

    BoxOffice boxOffice(EventView event) {
        TicketSalesView sales = tickets.getSales(List.of(event.id())).getOrDefault(event.id(), TicketSalesView.NONE);
        return new BoxOffice(Money.of(sales.gross(event.price()), Currencies.orDefault(event.currency())), event.ticketVatRate(), sales.sold());
    }

    /** El resultado. Vacío si no hay gastos apuntados, ni presupuesto, ni cierre. */
    Optional<ProfitAndLoss> profitAndLoss(EventView event) {
        BoxOffice boxOffice = boxOffice(event);
        Optional<ProductionAccounts> accounts = expenses.findAccounts(event.id(), event.promoterId());
        return costs(event, boxOffice, accounts).map(costs -> ProfitAndLossCalculator.calculate(boxOffice, invoicedIncome(event, boxOffice.gross().currency()),
                costs, closing(accounts, boxOffice.gross().currency())));
    }

    /** Los gastos apuntados en su producción o, si no hay ninguno, los de su presupuesto. Vacío si tampoco tiene presupuesto. */
    Optional<List<EventCost>> costs(EventView event, BoxOffice boxOffice) {
        return costs(event, boxOffice, expenses.findAccounts(event.id(), event.promoterId()));
    }

    private Optional<List<EventCost>> costs(EventView event, BoxOffice boxOffice, Optional<ProductionAccounts> accounts) {
        boolean cancelled = event.status() == EventView.Status.CANCELLED;
        String currency = boxOffice.gross().currency();
        return accounts.map(found -> found.costs().stream()
                        .filter(cost -> cost.actual() || !cancelled) // de lo cancelado solo cuesta lo que ya se debe, no lo previsto
                        .map(cost -> new EventCost(cost.subcategory(), Money.of(cost.amount(), currency), cost.variable())).toList())
                .or(() -> plans.findByEvent(new EventId(event.id()), PromoterId.of(event.promoterId()))
                        .map(plan -> cancelled ? List.of() : plan.costs(boxOffice)));
    }

    private Money invoicedIncome(EventView event, String currency) {
        return invoices.findByEvents(List.of(event.id()), event.promoterId()).stream().filter(income -> income.currency().equals(currency))
                .map(income -> Money.of(income.amount(), currency)).findFirst().orElseGet(() -> Money.zero(currency));
    }

    private static ClosingFigures closing(Optional<ProductionAccounts> accounts, String currency) {
        return accounts.map(ProductionAccounts::closing)
                .map(closing -> new ClosingFigures(Money.of(closing.revenue(), currency), Money.of(closing.costs(), currency))).orElse(null);
    }
}
