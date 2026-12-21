package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.valueobject.CostCategory;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.EventPnLDashboard;
import com.gresk.modules.finance.domain.model.valueobject.EventRevenueSnapshot;
import com.gresk.modules.finance.domain.port.out.ProductionCostProviderPort;
import com.gresk.shared.domain.valueobject.Money;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula el desglose de P&L de un evento al vuelo: no persiste nada, combina el
 * presupuesto (EventFinancialPlan) con la taquilla real (EventRevenueSnapshot).
 */
public final class ProfitAndLossCalculator {

    private ProfitAndLossCalculator() {
    }

    /** Con los gastos de la producción: el importe real o, si aún no hay factura, el previsto. */
    public static EventPnLDashboard calculate(List<ProductionCostProviderPort.Cost> costs, EventRevenueSnapshot revenue) {
        String currency = revenue.grossBoxOffice().currency();
        Money fixedTotal = Money.zero(currency);
        Money variableTotal = Money.zero(currency);
        Map<CostSubcategory, Money> breakdown = new EnumMap<>(CostSubcategory.class);
        for (var cost : costs) {
            Money amount = new Money(cost.amount(), currency);
            if (cost.variable()) variableTotal = variableTotal.add(amount);
            else fixedTotal = fixedTotal.add(amount);
            breakdown.merge(cost.category(), amount, Money::add);
        }
        return new EventPnLDashboard(revenue.grossBoxOffice(), fixedTotal, variableTotal,
                revenue.grossBoxOffice().amount().subtract(fixedTotal.amount()).subtract(variableTotal.amount()),
                currency, breakdown, revenue.ticketsSold());
    }

    /** Solo para eventos sin producción: con el presupuesto del evento. */
    public static EventPnLDashboard calculate(EventFinancialPlan plan, EventRevenueSnapshot revenue) {
        String currency = revenue.grossBoxOffice().currency();
        Money fixedTotal = Money.zero(currency);
        Money variableTotal = Money.zero(currency);
        Map<CostSubcategory, Money> breakdown = new EnumMap<>(CostSubcategory.class);

        for (CostLine line : plan.getCostLines()) {
            Money amount = line.resolveAmount(revenue.grossBoxOffice());
            if (line.category() == CostCategory.FIXED) {
                fixedTotal = fixedTotal.add(amount);
            } else {
                variableTotal = variableTotal.add(amount);
            }
            breakdown.merge(line.subcategory(), amount, Money::add);
        }

        var netProfit = revenue.grossBoxOffice().amount()
                .subtract(fixedTotal.amount())
                .subtract(variableTotal.amount());

        return new EventPnLDashboard(
                revenue.grossBoxOffice(), fixedTotal, variableTotal,
                netProfit, currency, breakdown, revenue.ticketsSold());
    }
}
