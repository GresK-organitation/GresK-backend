package com.gresk.modules.venue.domain.exception;

public class PromoterVenueProfileNotFoundException extends RuntimeException {
    public PromoterVenueProfileNotFoundException(String venueId) {
        super("No profile found for venue " + venueId);
    }
}
