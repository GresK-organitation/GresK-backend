package com.gresk.modules.show.domain.model;

/**
 * <pre>
 * BORRADOR ⇄ OPCION_HOLD → CONFIRMADO → EN_VENTA → EN_EJECUCION → FINALIZADO → LIQUIDADO
 * </pre>
 * De {@code BORRADOR} se puede pasar directamente a {@code CONFIRMADO}, y a {@code CANCELADO} desde cualquiera anterior a
 * {@code EN_EJECUCION}.
 */
public enum ShowStatus {
    BORRADOR,
    OPCION_HOLD,
    CONFIRMADO,
    EN_VENTA,
    EN_EJECUCION,
    FINALIZADO,
    LIQUIDADO,
    CANCELADO;

    public boolean canTransitionTo(ShowStatus target) {
        return switch (this) {
            case BORRADOR -> target == OPCION_HOLD || target == CONFIRMADO || target == CANCELADO;
            case OPCION_HOLD -> target == BORRADOR || target == CONFIRMADO || target == CANCELADO;
            case CONFIRMADO -> target == EN_VENTA || target == CANCELADO;
            case EN_VENTA -> target == EN_EJECUCION || target == CANCELADO;
            case EN_EJECUCION -> target == FINALIZADO;
            case FINALIZADO -> target == LIQUIDADO;
            case LIQUIDADO, CANCELADO -> false;
        };
    }

    public boolean isEditable() {
        return this == BORRADOR || this == OPCION_HOLD;
    }

    /** La ficha de venta se puede retocar un paso más que el resto: hasta que se abre la venta. */
    public boolean allowsListingDraftEdits() {
        return isEditable() || this == CONFIRMADO;
    }
}
