package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

import java.util.UUID;

/**
 * El recinto, tal como se escribió al reservar.
 *
 * @param venueId su ficha; {@code null} si se negocia con una sala que no está en el catálogo
 */
public record VenueRef(UUID venueId, String name, Territory territory) {

    public VenueRef {
        if (name == null || name.isBlank()) throw new InvalidBookingDataException("Indica el recinto");
        if (territory == null) throw new InvalidBookingDataException("Indica dónde está el recinto");
    }
}
