package com.gresk.shared.domain.exception;

/** La operación es correcta pero choca con el estado actual del recurso (409). */
public class ConflictException extends DomainException {

    public ConflictException(String code, String message, Object... args) {
        super(ErrorCategory.CONFLICT, code, message, args);
    }
}
