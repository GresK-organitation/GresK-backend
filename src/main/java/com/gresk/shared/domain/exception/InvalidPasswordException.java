package com.gresk.shared.domain.exception;

public class InvalidPasswordException extends ValidationException {
    public InvalidPasswordException(String message) {
        super("INVALID_PASSWORD", message);
    }
}
