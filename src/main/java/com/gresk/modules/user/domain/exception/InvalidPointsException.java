package com.gresk.modules.user.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidPointsException extends ValidationException {
    public InvalidPointsException(String message) {
        super("INVALID_POINTS", message);
    }
}
