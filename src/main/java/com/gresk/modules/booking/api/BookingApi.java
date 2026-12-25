package com.gresk.modules.booking.api;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Lo que otros módulos necesitan de una reserva de fecha. Siempre acotado a su promotora. */
public interface BookingApi {

    /** Las que existan de esas y sean de la promotora, sin un orden concreto. */
    List<BookingView> findAll(Collection<UUID> bookingIds, UUID promoterId);
}
