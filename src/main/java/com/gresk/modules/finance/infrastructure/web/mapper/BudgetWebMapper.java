package com.gresk.modules.finance.infrastructure.web.mapper;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.valueobject.BudgetDeviation;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.modules.finance.infrastructure.web.dto.CostLineResponse;
import com.gresk.modules.finance.infrastructure.web.dto.EventFinancialPlanResponse;
import com.gresk.modules.finance.infrastructure.web.dto.ProfitAndLossResponse;
import com.gresk.modules.finance.infrastructure.web.dto.SupplierInvoiceResponse;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

/** Presupuesto, resultado y facturas de proveedor. */
@Component
public class BudgetWebMapper {

    public EventFinancialPlanResponse toResponse(EventFinancialPlan plan) {
        return new EventFinancialPlanResponse(plan.getId().value(), plan.getEventId().value(), plan.getDeviationThresholdPercentage(),
                plan.getCostLines().stream().map(this::toResponse).toList());
    }

    public CostLineResponse toResponse(CostLine line) {
        Money budgeted = line.budgetedAmount();
        return new CostLineResponse(line.id().value(), line.category(), line.subcategory(), line.description(), budgeted == null ? null : budgeted.amount(),
                line.variablePercentage(), budgeted == null ? null : budgeted.currency());
    }

    public ProfitAndLossResponse toResponse(ProfitAndLoss result) {
        Map<CostSubcategory, BigDecimal> costs = new EnumMap<>(CostSubcategory.class);
        result.costs().forEach((subcategory, amount) -> costs.put(subcategory, amount.amount()));
        return new ProfitAndLossResponse(result.boxOffice().gross().amount(), result.boxOffice().vatRate(), result.boxOffice().net().amount(),
                result.invoicedIncome().amount(), result.income().amount(), result.fixedCosts().amount(), result.variableCosts().amount(), result.netProfit(),
                result.income().currency(), costs, result.boxOffice().ticketsSold(), result.closed());
    }

    public SupplierInvoiceResponse toResponse(SupplierInvoice invoice) {
        InvoiceParty supplier = invoice.getSupplier();
        BudgetDeviation deviation = invoice.getDeviation();
        return new SupplierInvoiceResponse(invoice.getId().value(), invoice.getEventId().value(), invoice.getCostLineId().value(), supplier.name(),
                supplier.taxId(), supplier.address(), supplier.country(), supplier.email(), invoice.getSupplierInvoiceNumber(), invoice.getAmount().amount(),
                invoice.getTaxAmount().amount(), invoice.total().amount(), invoice.getAmount().currency(), invoice.getIssueDate(), invoice.getDueDate(),
                deviation.budgeted() == null ? null : deviation.budgeted().amount(), deviation.percentage(), deviation.exceedsThreshold(), invoice.getStatus(),
                invoice.getDisputeReason());
    }
}
