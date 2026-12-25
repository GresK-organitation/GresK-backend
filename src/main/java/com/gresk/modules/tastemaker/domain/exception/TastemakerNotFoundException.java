package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** El perfil no existe, la cuenta no tiene ninguno o no es suyo. */
public class TastemakerNotFoundException extends NotFoundException {

    public TastemakerNotFoundException() {
        super("TASTEMAKER_NOT_FOUND", "No encontramos este perfil de creador.");
    }
}
