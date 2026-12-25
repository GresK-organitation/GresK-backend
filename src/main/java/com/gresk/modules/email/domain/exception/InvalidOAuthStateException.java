package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** La vuelta de Google no es de una conexión que hayamos empezado, o ha tardado demasiado. */
public class InvalidOAuthStateException extends ValidationException {

    public InvalidOAuthStateException() {
        super("INVALID_OAUTH_STATE", "La conexión con Gmail no existe o ha caducado");
    }
}
