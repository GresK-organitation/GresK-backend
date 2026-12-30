package com.gresk.modules.event.api;

import java.util.UUID;

/** Lo que la venta de entradas necesita del evento. */
public interface EventTicketingApi {

    /**
     * Comprueba que el evento está a la venta y ocupa una plaza. Participa en la transacción de
     * quien llama: si se deshace, la plaza queda libre.
     *
     * @throws com.gresk.shared.domain.exception.ConflictException {@code EVENT_NOT_ON_SALE},
     *         {@code EVENT_ALREADY_STARTED} o {@code TICKETS_SOLD_OUT}
     */
    ReservedSeatView reserveSeat(UUID eventId);

    /** Libera una plaza ocupada con {@link #reserveSeat}. Participa en la transacción de quien llama. */
    void releaseSeat(UUID eventId);

    /**
     * Comprueba que ya se puede entrar: desde 6 horas antes del concierto hasta 8 después de que empiece.
     *
     * @throws com.gresk.shared.domain.exception.ConflictException {@code EVENT_DOORS_CLOSED} fuera de ese rato
     */
    void requireDoorsOpen(UUID eventId);

    /** Si el evento existe y es de esa promotora. */
    boolean isOwnedBy(UUID eventId, UUID promoterId);
}
