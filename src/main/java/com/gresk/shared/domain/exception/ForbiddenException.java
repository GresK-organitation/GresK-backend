package com.gresk.shared.domain.exception;

/** Quien hace la petición no tiene permiso para hacerla (403). */
public class ForbiddenException extends DomainException {

    public ForbiddenException(String code, String message, Object... args) {
        super(ErrorCategory.FORBIDDEN, code, message, args);
    }
}
