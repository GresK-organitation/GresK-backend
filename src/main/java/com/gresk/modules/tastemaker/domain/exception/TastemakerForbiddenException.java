package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** El creador ya no está en activo. */
public class TastemakerForbiddenException extends ForbiddenException {

    public TastemakerForbiddenException(String message) {
        super("TASTEMAKER_FORBIDDEN", message);
    }
}
