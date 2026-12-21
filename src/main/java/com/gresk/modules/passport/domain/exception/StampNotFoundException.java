package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class StampNotFoundException extends NotFoundException {
    public StampNotFoundException(String message) { super("STAMP_NOT_FOUND", message); }
}
