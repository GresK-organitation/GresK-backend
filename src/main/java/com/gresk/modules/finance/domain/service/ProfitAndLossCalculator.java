package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.EventRevenue;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Suma lo que entra y resta lo que cuesta un concierto. */
public final class ProfitAndLossCalculator {

    private ProfitAndLossCalculator() {}

    public static ProfitAndLoss calculate(EventRevenue revenue, List<EventCost> costs) {
        Money gross = revenue.grossBoxOffice();
        Money fixed = Money.zero(gross.currency());
        Money variable = Money.zero(gross.currency());
        Map<CostSubcategory, Money> bySubcategory = new EnumMap<>(CostSubcategory.class);
        for (EventCost cost : costs) {
            if (cost.variable()) variable = variable.add(cost.amount());
            else fixed = fixed.add(cost.amount());
            bySubcategory.merge(cost.subcategory(), cost.amount(), Money::add);
        }
        BigDecimal net = gross.amount().subtract(fixed.amount()).subtract(variable.amount());
        return new ProfitAndLoss(gross, fixed, variable, net, bySubcategory, revenue.ticketsSold());
    }
}
