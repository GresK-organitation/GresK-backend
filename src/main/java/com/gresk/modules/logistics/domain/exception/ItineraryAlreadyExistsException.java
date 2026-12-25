package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

/** Una gira solo tiene un itinerario. */
public class ItineraryAlreadyExistsException extends ConflictException {

    public ItineraryAlreadyExistsException(UUID tourId) {
        super("ITINERARY_ALREADY_EXISTS", "An itinerary already exists for tour: " + tourId);
    }
}
