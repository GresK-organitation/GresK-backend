package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class StampNotFoundException extends DomainException {
    public StampNotFoundException(String message) { super(message); }
}
