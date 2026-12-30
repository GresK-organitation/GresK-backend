package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Suma lo que entra y resta lo que cuesta un concierto. */
public final class ProfitAndLossCalculator {

    private ProfitAndLossCalculator() {}

    public static ProfitAndLoss calculate(BoxOffice boxOffice, List<EventCost> costs) {
        Money income = boxOffice.net();
        Money fixed = Money.zero(income.currency());
        Money variable = Money.zero(income.currency());
        Map<CostSubcategory, Money> bySubcategory = new EnumMap<>(CostSubcategory.class);
        for (EventCost cost : costs) {
            if (cost.variable()) variable = variable.add(cost.amount());
            else fixed = fixed.add(cost.amount());
            bySubcategory.merge(cost.subcategory(), cost.amount(), Money::add);
        }
        BigDecimal net = income.amount().subtract(fixed.amount()).subtract(variable.amount());
        return new ProfitAndLoss(boxOffice, income, fixed, variable, net, bySubcategory);
    }
}
