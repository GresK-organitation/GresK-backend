package com.gresk.modules.booking.application.query;

import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;

import java.time.Instant;
import java.util.UUID;

/** @param excludeBookingId la reserva que se está cambiando, para no compararla consigo misma; puede ser {@code null} */
public record CheckExclusivityQuery(UUID promoterId, UUID artistId, VenueRef venue, Instant eventDate,
                                    TerritorialExclusivity exclusivity, UUID excludeBookingId) {}
