package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** No existe o es de otra promotora. */
public class ShowNotFoundException extends NotFoundException {

    public ShowNotFoundException(UUID id) {
        super("SHOW_NOT_FOUND", "Producción no encontrada: " + id);
    }
}
