package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ItineraryNotFoundException extends NotFoundException {
    public ItineraryNotFoundException(String itineraryId) {
        super("ITINERARY_NOT_FOUND", "Itinerary not found: " + itineraryId);
    }
}
