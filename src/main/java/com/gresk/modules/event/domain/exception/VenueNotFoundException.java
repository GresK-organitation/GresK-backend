package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class VenueNotFoundException extends NotFoundException {
    public VenueNotFoundException(String venueId) {
        super("VENUE_NOT_FOUND", "Venue not found: " + venueId);
    }
}
