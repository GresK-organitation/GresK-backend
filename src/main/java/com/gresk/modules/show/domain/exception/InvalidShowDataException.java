package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato de la producción que no puede ser. */
public class InvalidShowDataException extends ValidationException {

    public InvalidShowDataException(String message) {
        super("INVALID_SHOW_DATA", message);
    }
}
