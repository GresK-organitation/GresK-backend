package com.gresk.modules.user.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidIdException extends ValidationException {
    public InvalidIdException(String message) {
        super("INVALID_ID", message);
    }
}
