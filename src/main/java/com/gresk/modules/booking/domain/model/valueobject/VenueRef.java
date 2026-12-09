package com.gresk.modules.booking.domain.model.valueobject;

import java.util.UUID;

/**
 * Referencia débil a un recinto del catálogo global {@code venue}. {@code venueId} es opcional
 * porque un booking puede negociarse antes de que el recinto exista en el catálogo (o ni siquiera
 * llegue a confirmarse); {@code venueName}/{@code territory} van denormalizados en el propio
 * Booking porque una negociación no debe romperse si el venue se edita o desaparece después.
 */
public record VenueRef(UUID venueId, String venueName, Territory territory) {

    public VenueRef {
        if (venueName == null || venueName.isBlank()) {
            throw new IllegalArgumentException("VenueRef venueName must not be blank");
        }
        if (territory == null) {
            throw new IllegalArgumentException("VenueRef territory must not be null");
        }
    }

    public static VenueRef of(UUID venueId, String venueName, Territory territory) {
        return new VenueRef(venueId, venueName, territory);
    }
}
