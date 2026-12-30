package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Un gasto tal como lo ve la promotora. {@code budget} y {@code actual} van sin IVA; {@code total}, {@code paid} y {@code pending}, con impuestos.
 *
 * @param nextPayment {@code null} si no hay nada que pagar
 * @param artistFee   {@code null} si no sale de un contrato
 */
public record ExpenseLine(UUID id, UUID showId, CostSubcategory category, String beneficiary, String concept, BigDecimal budget,
                          BigDecimal budgetPercentage, BigDecimal actual, BigDecimal vatRate, BigDecimal vatAmount, BigDecimal withholdingRate,
                          BigDecimal withholdingAmount, BigDecimal total, BigDecimal paid, BigDecimal pending, NextPayment nextPayment, LocalDate dueDate,
                          boolean overdue, ExpenseStatus status, String note, String invoiceNumber, String iban, String documentName,
                          LocalDate paidDate, String paymentMethod, ArtistFee artistFee) {

    /**
     * Lo que toca pagar ahora: el siguiente plazo del artista o el importe entero del gasto.
     *
     * @param installmentId {@code null} si no es un plazo
     */
    public record NextPayment(BigDecimal amount, String label, UUID installmentId) {}

    public boolean fromContract() {
        return artistFee != null;
    }

    /** Lo que cuenta para el resultado: el real o, mientras no llega la factura, el previsto. */
    public BigDecimal forecast() {
        if (actual != null) return actual;
        return budget != null ? budget : BigDecimal.ZERO;
    }

    /** Si se previó como porcentaje de la taquilla. */
    public boolean variable() {
        return budgetPercentage != null;
    }
}
