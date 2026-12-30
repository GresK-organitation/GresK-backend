package com.gresk.modules.expense.infrastructure.web.mapper;

import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseTotals;
import com.gresk.modules.expense.domain.model.valueobject.Production;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseRegisterResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseSummaryResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseTotalsResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ProductionResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseWebMapper {

    public ExpenseRegisterResponse toResponse(ExpenseRegister register) {
        return new ExpenseRegisterResponse(toResponse(register.production()), toResponse(register.totals()), toResponses(register.lines()),
                register.closingBlockers().stream().map(blocker -> new ExpenseRegisterResponse.ClosingBlocker(blocker.message(), blocker.expenseId()))
                        .toList());
    }

    public ExpenseSummaryResponse toSummary(ExpenseRegister register) {
        return new ExpenseSummaryResponse(toResponse(register.production()), toResponse(register.totals()), toResponses(register.unpaidLines()));
    }

    private List<ExpenseResponse> toResponses(List<ExpenseLine> lines) {
        return lines.stream().map(ExpenseWebMapper::toResponse).toList();
    }

    private static ProductionResponse toResponse(Production production) {
        Production.Closing closing = production.closing();
        return new ProductionResponse(production.id(), production.name(), production.status(), production.date(), production.eventId(),
                production.ticketsSold(), production.ticketsUsed(), production.grossBoxOffice(), production.ticketVatRate(), production.netBoxOffice(),
                production.invoicedIncome(), production.currency(), closing == null ? null
                : new ProductionResponse.Closing(closing.attendance(), closing.revenue(), closing.costs(), closing.net(), closing.closedAt()));
    }

    private static ExpenseTotalsResponse toResponse(ExpenseTotals totals) {
        return new ExpenseTotalsResponse(totals.budget(), totals.actual(), totals.estimated(), totals.paid(), totals.pending(), totals.fixedCosts(),
                totals.variableCosts(), totals.missing(), totals.toReview(), totals.unpaid());
    }

    private static ExpenseResponse toResponse(ExpenseLine line) {
        ExpenseLine.NextPayment next = line.nextPayment();
        return new ExpenseResponse(line.id(), line.showId(), line.fromContract(), line.category(), line.beneficiary(), line.concept(), line.budget(),
                line.budgetPercentage(), line.actual(), line.vatRate(), line.vatAmount(), line.withholdingRate(), line.withholdingAmount(), line.total(),
                line.paid(), line.pending(), next == null ? null : new ExpenseResponse.NextPayment(next.amount(), next.label(), next.installmentId()),
                line.dueDate(), line.overdue(), line.status(), line.note(), line.invoiceNumber(), line.iban(), line.documentName(), line.paidDate(),
                line.paymentMethod(), line.artistFee() == null ? null : toResponse(line.artistFee()));
    }

    private static ExpenseResponse.ArtistContract toResponse(ArtistFee fee) {
        ArtistFee.Settlement settlement = fee.settlement();
        return new ExpenseResponse.ArtistContract(fee.contractId(), fee.showId(), fee.reference(), fee.contractStatus(), fee.artistName(), fee.fee(),
                fee.withholdingType(), fee.withholdingRate(), fee.signedPdf(), settlement == null ? null
                : new ExpenseResponse.Settlement(settlement.id(), settlement.status(), settlement.dealType(), settlement.netBoxOffice(),
                        settlement.guaranteed(), settlement.percentageComponent(), settlement.payable()),
                fee.installments().stream().map(installment -> new ExpenseResponse.Installment(installment.id(), installment.purpose(),
                        installment.description(), installment.amount(), installment.dueDate(), installment.status(), installment.paidDate(),
                        installment.withheld())).toList());
    }
}
