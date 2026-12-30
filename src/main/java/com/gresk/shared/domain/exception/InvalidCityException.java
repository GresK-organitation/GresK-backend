package com.gresk.shared.domain.exception;


public class InvalidCityException extends ValidationException {
    public InvalidCityException(String message) {
        super("INVALID_CITY", message);
    }
}
