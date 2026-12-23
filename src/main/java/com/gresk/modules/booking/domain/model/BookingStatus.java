package com.gresk.modules.booking.domain.model;

import java.util.Set;

/** El recorrido de una reserva de fecha, con el sistema de primera y segunda opción del sector. */
public enum BookingStatus {
    /** Primera opción: caduca. */
    HOLD_1,
    /** Segunda opción: caduca. */
    HOLD_2,
    CONFIRMED,
    CANCELLED,
    /** Era una opción y ha pasado su caducidad. */
    EXPIRED;

    /** Las que ocupan la fecha del artista. */
    public static final Set<BookingStatus> ACTIVE = Set.of(HOLD_1, HOLD_2, CONFIRMED);

    public boolean canTransitionTo(BookingStatus target) {
        return switch (this) {
            case HOLD_1 -> target != HOLD_1;
            case HOLD_2 -> target == CONFIRMED || target == CANCELLED || target == EXPIRED;
            case CONFIRMED -> target == CANCELLED;
            case CANCELLED, EXPIRED -> false;
        };
    }

    public boolean isHold() {
        return this == HOLD_1 || this == HOLD_2;
    }

    public boolean isTerminal() {
        return this == CANCELLED || this == EXPIRED;
    }
}
