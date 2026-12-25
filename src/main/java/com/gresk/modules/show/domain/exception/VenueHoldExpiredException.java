package com.gresk.modules.show.domain.exception;

import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.shared.domain.exception.ConflictException;

public class VenueHoldExpiredException extends ConflictException {

    public VenueHoldExpiredException(ShowId id) {
        super("VENUE_HOLD_EXPIRED", "Ha caducado la opción de la producción " + id);
    }
}
