package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato de la ficha de la sala que no puede ser. */
public class InvalidVenueDataException extends ValidationException {
    public InvalidVenueDataException(String message) {
        super("INVALID_VENUE_DATA", message);
    }
}
