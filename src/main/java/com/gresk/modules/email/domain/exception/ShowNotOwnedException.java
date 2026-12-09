package com.gresk.modules.email.domain.exception;

import java.util.UUID;

/** La producción no existe o no pertenece a la promotora autenticada. */
public class ShowNotOwnedException extends RuntimeException {
    public ShowNotOwnedException(UUID showId) {
        super("Producción no encontrada o de otra promotora: " + showId);
    }
}
