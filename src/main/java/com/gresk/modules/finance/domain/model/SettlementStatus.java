package com.gresk.modules.finance.domain.model;

public enum SettlementStatus {
    /** Se puede recalcular. */
    DRAFT,
    /** Cerrada: ya no cambia, y su saldo está pendiente de pago. */
    APPROVED,
    PAID,
    VOIDED
}
