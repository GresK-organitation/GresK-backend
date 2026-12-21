package com.gresk.modules.expense.domain.model;

import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Un gasto tal como lo ve la promotora. {@code budget} y {@code actual} van sin IVA; el resto, con impuestos. */
public record ExpenseView(
        UUID id, UUID showId, boolean fromContract, CostSubcategory category, String beneficiary, String concept,
        BigDecimal budget, BigDecimal budgetPercentage, BigDecimal actual,
        BigDecimal vatRate, BigDecimal vatAmount, BigDecimal withholdingRate, BigDecimal withholdingAmount,
        BigDecimal total, BigDecimal paid, BigDecimal pending, NextPayment nextPayment,
        LocalDate dueDate, boolean overdue, ExpenseStatus status, String note, String invoiceNumber, String iban,
        String documentName, LocalDate paidDate, String paymentMethod, ContractFee contract) {

    /** Lo que toca pagar ahora: el siguiente plazo del artista o el importe entero del gasto. */
    public record NextPayment(BigDecimal amount, String label, UUID installmentId) {}

    /** Coste que cuenta para el resultado: el real o, mientras no llega la factura, el previsto. */
    public BigDecimal forecast() {
        if (actual != null) return actual;
        return budget != null ? budget : BigDecimal.ZERO;
    }

    public boolean variable() {
        return budgetPercentage != null;
    }

    public record Totals(BigDecimal budget, BigDecimal actual, BigDecimal estimated, BigDecimal paid, BigDecimal pending,
                         BigDecimal fixedCosts, BigDecimal variableCosts, int missing, int toReview, int unpaid) {

        public static Totals of(List<ExpenseView> rows) {
            BigDecimal budget = BigDecimal.ZERO, actual = BigDecimal.ZERO, estimated = BigDecimal.ZERO;
            BigDecimal paid = BigDecimal.ZERO, pending = BigDecimal.ZERO, fixed = BigDecimal.ZERO, variable = BigDecimal.ZERO;
            int missing = 0, review = 0, unpaid = 0;
            for (ExpenseView e : rows) {
                if (e.budget != null) budget = budget.add(e.budget);
                if (e.actual != null) actual = actual.add(e.actual);
                else estimated = estimated.add(e.forecast());
                paid = paid.add(e.paid);
                pending = pending.add(e.pending);
                if (e.variable()) variable = variable.add(e.forecast());
                else fixed = fixed.add(e.forecast());
                if (e.status == ExpenseStatus.MISSING) missing++;
                if (e.status == ExpenseStatus.REVIEW) review++;
                if (e.pending.signum() > 0) unpaid++;
            }
            return new Totals(budget, actual, estimated, paid, pending, fixed, variable, missing, review, unpaid);
        }

        public BigDecimal forecast() {
            return actual.add(estimated);
        }
    }
}
