package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** La vuelta del proveedor no es de una conexión que hayamos empezado, o ha tardado demasiado. */
public class InvalidOAuthStateException extends ValidationException {

    public InvalidOAuthStateException() {
        super("INVALID_OAUTH_STATE", "La conexión con el calendario no existe o ha caducado");
    }
}
