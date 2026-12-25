package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.VenueId;

public class PromoterVenueProfileNotFoundException extends NotFoundException {
    public PromoterVenueProfileNotFoundException(VenueId id) {
        super("VENUE_PROFILE_NOT_FOUND", "Sin notas de la promotora sobre la sala " + id);
    }
}
