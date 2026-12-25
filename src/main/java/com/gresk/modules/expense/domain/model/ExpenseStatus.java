package com.gresk.modules.expense.domain.model;

public enum ExpenseStatus {
    /** Previsto, pero aún no hay factura (o el contrato del artista está sin firmar). */
    MISSING,
    /** Hay importe real y falta que la promotora lo apruebe. */
    REVIEW,
    APPROVED,
    PAID
}
