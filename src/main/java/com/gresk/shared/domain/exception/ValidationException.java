package com.gresk.shared.domain.exception;

/** Un dato recibido no es válido (400). */
public class ValidationException extends DomainException {

    public ValidationException(String code, String message, Object... args) {
        super(ErrorCategory.VALIDATION, code, message, args);
    }
}
