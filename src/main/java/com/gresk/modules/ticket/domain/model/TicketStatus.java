package com.gresk.modules.ticket.domain.model;

public enum TicketStatus {
    /** Plaza reservada a la espera del cobro; caduca si no se confirma. */
    PENDING_PAYMENT,
    PURCHASED,
    USED,
    CANCELLED;

    /** Entrada pagada y no anulada, usada o no: la que cuenta como venta. */
    public boolean isSold() {
        return this == PURCHASED || this == USED;
    }
}
