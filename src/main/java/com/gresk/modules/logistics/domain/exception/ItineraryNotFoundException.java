package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El itinerario no existe, es de otra promotora o la gira aún no lo tiene. */
public class ItineraryNotFoundException extends NotFoundException {

    /** @param id del itinerario o de su gira */
    public ItineraryNotFoundException(UUID id) {
        super("ITINERARY_NOT_FOUND", "Itinerary not found: " + id);
    }
}
