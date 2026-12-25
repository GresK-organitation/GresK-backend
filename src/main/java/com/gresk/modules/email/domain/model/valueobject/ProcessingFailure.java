package com.gresk.modules.email.domain.model.valueobject;

import com.gresk.modules.email.domain.exception.AiBadResponseException;
import com.gresk.modules.email.domain.exception.AiLimitReachedException;
import com.gresk.modules.email.domain.exception.AiUnavailableException;

/** Por qué no se pudo clasificar un correo. Es lo que se guarda y lo que se enseña: nunca el mensaje de una excepción. */
public enum ProcessingFailure {
    /** La IA no contesta o ha dado un error. */
    AI_UNAVAILABLE,
    /** La IA ha contestado algo que no se entiende. */
    AI_BAD_RESPONSE,
    /** La promotora ha gastado lo que tiene para hoy. */
    AI_LIMIT_REACHED,
    UNEXPECTED;

    public static ProcessingFailure of(RuntimeException error) {
        return switch (error) {
            case AiUnavailableException ignored -> AI_UNAVAILABLE;
            case AiBadResponseException ignored -> AI_BAD_RESPONSE;
            case AiLimitReachedException ignored -> AI_LIMIT_REACHED;
            default -> UNEXPECTED;
        };
    }
}
