package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import java.util.UUID;

/** La producción no existe o no pertenece a la promotora autenticada. */
public class ShowNotOwnedException extends NotFoundException {
    public ShowNotOwnedException(UUID showId) {
        super("SHOW_NOT_FOUND", "Producción no encontrada o de otra promotora: " + showId);
    }
}
