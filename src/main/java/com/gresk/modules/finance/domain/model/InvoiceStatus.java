package com.gresk.modules.finance.domain.model;

/** Si una factura está cobrada. Es lo único que cambia después de emitirla. */
public enum InvoiceStatus {
    /** Pendiente de cobro. Una rectificativa en este estado es dinero por devolver. */
    ISSUED,
    /** Cobrada o, si es una rectificativa, devuelta. */
    PAID,
    /** No hay nada que cobrar: una rectificativa la anula, o es la propia rectificativa. */
    CANCELLED
}
