package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class PassportNotFoundException extends NotFoundException {
    public PassportNotFoundException(String message) { super("PASSPORT_NOT_FOUND", message); }
}
