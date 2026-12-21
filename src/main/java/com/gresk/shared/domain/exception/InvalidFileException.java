package com.gresk.shared.domain.exception;

/** El fichero que se intenta subir no se puede aceptar. El mensaje es para el usuario. */
public class InvalidFileException extends BusinessRuleException {

    public InvalidFileException(String message) {
        super("INVALID_FILE", message);
    }
}
