package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class VenueHoldExpiredException extends ConflictException {
    public VenueHoldExpiredException(String showId) {
        super("VENUE_HOLD_EXPIRED", "Venue hold has expired for show: " + showId);
    }
}
