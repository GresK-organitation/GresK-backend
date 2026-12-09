package com.gresk.modules.email.domain.exception;

/** La operación no es válida para el estado actual del correo (p. ej. reprocesar uno ya procesado). */
public class InvalidEmailStateException extends RuntimeException {
    public InvalidEmailStateException(String message) {
        super(message);
    }
}
