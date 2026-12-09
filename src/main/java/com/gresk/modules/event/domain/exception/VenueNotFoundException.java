package com.gresk.modules.event.domain.exception;

public class VenueNotFoundException extends RuntimeException {
    public VenueNotFoundException(String venueId) {
        super("Venue not found: " + venueId);
    }
}
