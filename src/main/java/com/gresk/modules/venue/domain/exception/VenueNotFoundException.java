package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.VenueId;

public class VenueNotFoundException extends NotFoundException {
    public VenueNotFoundException(VenueId id) {
        super("VENUE_NOT_FOUND", "No existe la sala " + id);
    }
}
