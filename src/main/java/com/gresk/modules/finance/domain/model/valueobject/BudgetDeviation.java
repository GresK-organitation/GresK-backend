package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * Cuánto se aparta una factura de lo presupuestado.
 *
 * @param budgeted         sin IVA, como estaba al registrar la factura; {@code null} si era un porcentaje de la taquilla
 * @param percentage       positivo si cuesta más; {@code null} si no hay importe con el que comparar
 * @param exceedsThreshold si pasa del umbral del presupuesto, por arriba o por abajo
 */
public record BudgetDeviation(Money budgeted, BigDecimal percentage, boolean exceedsThreshold) {

    /** Los dos importes van sin IVA. */
    public static BudgetDeviation between(Money budgeted, Money invoiced, BigDecimal threshold) {
        if (budgeted == null || budgeted.isZero()) return new BudgetDeviation(budgeted, null, false);
        BigDecimal percentage = invoiced.amount().subtract(budgeted.amount()).movePointRight(2)
                .divide(budgeted.amount(), Money.SCALE, Money.ROUNDING);
        return new BudgetDeviation(budgeted, percentage, percentage.abs().compareTo(threshold) > 0);
    }
}
