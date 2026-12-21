package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La operación no es válida para el estado actual del correo (p. ej. reprocesar uno ya procesado). */
public class InvalidEmailStateException extends ConflictException {
    public InvalidEmailStateException(String message) {
        super("INVALID_EMAIL_STATE", message);
    }
}
