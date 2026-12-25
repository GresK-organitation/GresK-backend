package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.model.ExpenseStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Los totales de una producción.
 *
 * @param estimated lo previsto de los gastos que aún no tienen factura
 * @param missing   cuántos están sin factura
 * @param toReview  cuántos están por revisar
 * @param unpaid    a cuántos les queda algo por pagar
 */
public record ExpenseTotals(BigDecimal budget, BigDecimal actual, BigDecimal estimated, BigDecimal paid, BigDecimal pending, BigDecimal fixedCosts,
                            BigDecimal variableCosts, int missing, int toReview, int unpaid) {

    public static ExpenseTotals of(List<ExpenseLine> lines) {
        return new ExpenseTotals(sum(lines, ExpenseLine::budget), sum(lines, ExpenseLine::actual),
                sum(lines, line -> line.actual() == null ? line.forecast() : null), sum(lines, ExpenseLine::paid), sum(lines, ExpenseLine::pending),
                sum(lines, line -> line.variable() ? null : line.forecast()), sum(lines, line -> line.variable() ? line.forecast() : null),
                count(lines, line -> line.status() == ExpenseStatus.MISSING), count(lines, line -> line.status() == ExpenseStatus.REVIEW),
                count(lines, line -> line.pending().signum() > 0));
    }

    private static BigDecimal sum(List<ExpenseLine> lines, Function<ExpenseLine, BigDecimal> amount) {
        return lines.stream().map(amount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static int count(List<ExpenseLine> lines, Predicate<ExpenseLine> condition) {
        return (int) lines.stream().filter(condition).count();
    }
}
