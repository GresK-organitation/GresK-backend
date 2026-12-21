package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class VenueNotFoundException extends NotFoundException {
    public VenueNotFoundException(String id) {
        super("VENUE_NOT_FOUND", "Venue not found: " + id);
    }
}
