package com.gresk.shared.domain.exception;

public class InvalidDescriptionException extends ValidationException {
    public InvalidDescriptionException(String message) {
        super("INVALID_DESCRIPTION", message);
    }
}
