package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.ClosingFigures;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Suma lo que entra y resta lo que cuesta un concierto. */
public final class ProfitAndLossCalculator {

    private ProfitAndLossCalculator() {}

    /** @param closing {@code null} si la producción sigue abierta; si no, mandan sus cifras */
    public static ProfitAndLoss calculate(BoxOffice boxOffice, Money invoicedIncome, List<EventCost> costs, ClosingFigures closing) {
        List<EventCost> all = closing == null ? costs : upTo(closing.costs(), costs);
        Money income = closing == null ? boxOffice.net().add(invoicedIncome) : closing.revenue();
        Money variable = Money.zero(income.currency());
        Money total = Money.zero(income.currency());
        Map<CostSubcategory, Money> bySubcategory = new EnumMap<>(CostSubcategory.class);
        for (EventCost cost : all) {
            total = total.add(cost.amount());
            if (cost.variable()) variable = variable.add(cost.amount());
            bySubcategory.merge(cost.subcategory(), cost.amount(), Money::add);
        }
        BigDecimal net = income.amount().subtract(total.amount());
        return new ProfitAndLoss(boxOffice, invoicedIncome, income, total.subtract(variable), variable, net, bySubcategory, closing != null);
    }

    /** Los mismos gastos, para que sumen lo del cierre: lo que falte por explicar va en «otros» y, si sobra, no se reparten. */
    private static List<EventCost> upTo(Money closed, List<EventCost> costs) {
        Money recorded = costs.stream().map(EventCost::amount).reduce(Money.zero(closed.currency()), Money::add);
        if (recorded.isGreaterThan(closed)) return List.of(new EventCost(CostSubcategory.OTHER, closed, false));
        if (recorded.equals(closed)) return costs;
        return Stream.concat(costs.stream(), Stream.of(new EventCost(CostSubcategory.OTHER, closed.subtract(recorded), false))).toList();
    }
}
