package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class StampAlreadyRevokedException extends ConflictException {
    public StampAlreadyRevokedException(String message) { super("STAMP_ALREADY_REVOKED", message); }
}
