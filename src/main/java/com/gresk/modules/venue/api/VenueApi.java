package com.gresk.modules.venue.api;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.Optional;
import java.util.UUID;

/** Consulta del catálogo de salas para los demás módulos. */
public interface VenueApi {

    Optional<VenueView> find(UUID venueId);

    /** @throws NotFoundException {@code VENUE_NOT_FOUND} si no existe */
    VenueView get(UUID venueId);

    /**
     * El aforo de una sala por su código, sin distinguir mayúsculas.
     *
     * @throws NotFoundException {@code VENUE_NOT_FOUND} o {@code CAPACITY_CONFIGURATION_NOT_FOUND}
     */
    VenueCapacityView getCapacity(UUID venueId, String code);
}
