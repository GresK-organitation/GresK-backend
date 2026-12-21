package com.gresk.shared.domain.exception;

public class InvalidNameException extends ValidationException {
    public InvalidNameException(String message) {
        super("INVALID_NAME", message);
    }
}
