package com.gresk.shared.domain.exception;


public class InvalidIdException extends ValidationException {
    public InvalidIdException(String message) {
        super("INVALID_ID", message);
    }
}
