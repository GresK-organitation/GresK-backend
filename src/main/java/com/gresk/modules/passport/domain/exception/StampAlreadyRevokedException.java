package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** El sello ya estaba retirado. */
public class StampAlreadyRevokedException extends ConflictException {

    public StampAlreadyRevokedException() {
        super("STAMP_ALREADY_REVOKED", "Este sello ya estaba revocado.");
    }
}
