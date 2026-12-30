package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato del rider no es válido. El mensaje es para la promotora. */
public class InvalidRiderDataException extends ValidationException {

    public InvalidRiderDataException(String message) {
        super("INVALID_RIDER_DATA", message);
    }
}
