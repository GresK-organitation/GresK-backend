package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Los costes e ingresos previstos de una producción, y las cuentas que salen de ellos. */
public record FinancialSimulation(List<CostLineItem> costLineItems, RevenueAssumptions revenueAssumptions) {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public FinancialSimulation {
        costLineItems = costLineItems == null ? List.of() : List.copyOf(costLineItems);
        if (revenueAssumptions == null) throw new InvalidShowDataException("Faltan los ingresos previstos.");
    }

    /** Cuántas entradas cubren los costes y qué queda si se vende lo previsto de ese aforo. */
    public FinancialViabilityReport calculateBreakEven(int capacity) {
        BigDecimal fixedCosts = sum(CostNature.FIXED);
        BigDecimal variableCost = sum(CostNature.VARIABLE_PER_ATTENDEE);
        BigDecimal price = revenueAssumptions.avgTicketPrice();
        BigDecimal margin = price.subtract(variableCost);

        int attendance = BigDecimal.valueOf(capacity).multiply(revenueAssumptions.expectedSelloutPercent().asFraction())
                .setScale(0, RoundingMode.HALF_UP).intValue();
        BigDecimal revenue = price.multiply(BigDecimal.valueOf(attendance));
        BigDecimal profit = revenue.subtract(fixedCosts).subtract(variableCost.multiply(BigDecimal.valueOf(attendance)));

        Integer breakEven = margin.signum() > 0 ? toInt(fixedCosts.divide(margin, 0, RoundingMode.CEILING)) : null;
        return new FinancialViabilityReport(money(fixedCosts), money(variableCost), money(margin),
                breakEven, breakEven == null ? null : percent(breakEven, capacity),
                attendance, money(revenue), money(profit),
                breakEven == null || attendance == 0 ? null : percent((long) attendance - breakEven, attendance),
                breakEven != null && breakEven <= capacity);
    }

    private BigDecimal sum(CostNature nature) {
        return costLineItems.stream().filter(item -> item.nature() == nature).map(CostLineItem::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Con un margen de céntimos, las entradas necesarias pueden no caber en un entero. */
    private static int toInt(BigDecimal value) {
        return value.min(BigDecimal.valueOf(Integer.MAX_VALUE)).intValue();
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_EVEN);
    }

    private static BigDecimal percent(long part, int total) {
        return BigDecimal.valueOf(part).multiply(HUNDRED).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
