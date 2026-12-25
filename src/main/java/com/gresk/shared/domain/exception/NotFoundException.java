package com.gresk.shared.domain.exception;

/** El recurso no existe, o no es de quien lo pide (404). */
public class NotFoundException extends DomainException {

    public NotFoundException(String code, String message, Object... args) {
        super(ErrorCategory.NOT_FOUND, code, message, args);
    }
}
