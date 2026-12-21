package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class PromoterVenueProfileNotFoundException extends NotFoundException {
    public PromoterVenueProfileNotFoundException(String venueId) {
        super("VENUE_PROFILE_NOT_FOUND", "No profile found for venue " + venueId);
    }
}
