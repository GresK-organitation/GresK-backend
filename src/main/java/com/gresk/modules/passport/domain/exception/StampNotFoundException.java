package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** El sello no existe. */
public class StampNotFoundException extends NotFoundException {

    public StampNotFoundException() {
        super("STAMP_NOT_FOUND", "No encontramos este sello.");
    }
}
