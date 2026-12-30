package com.gresk.shared.domain.exception;

/** Falta iniciar sesión, o las credenciales no son válidas (401). */
public class UnauthorizedException extends DomainException {

    public UnauthorizedException(String code, String message, Object... args) {
        super(ErrorCategory.UNAUTHORIZED, code, message, args);
    }
}
