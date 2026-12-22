package com.gresk.modules.show.domain.port.out;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** Lo que una producción necesita saber de la sala que elige. */
public interface VenueTechnicalFileQueryPort {

    /** @throws NotFoundException {@code VENUE_NOT_FOUND} si no existe */
    VenueSummary getVenue(UUID venueId);

    /** @throws NotFoundException {@code CAPACITY_CONFIGURATION_NOT_FOUND} si la sala no tiene ese aforo */
    VenueCapacity getCapacity(UUID venueId, String capacityConfigCode);

    /** {@code true} si el equipo de Gresk ya revisó la ficha técnica del recinto. */
    boolean isVerified(UUID venueId);

    record VenueSummary(UUID venueId, String name, String street, String city, String country, Double latitude, Double longitude) {}

    record VenueCapacity(String code, String label, int maxCapacity) {}
}
