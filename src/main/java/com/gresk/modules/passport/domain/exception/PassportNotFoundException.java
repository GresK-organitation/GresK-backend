package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class PassportNotFoundException extends DomainException {
    public PassportNotFoundException(String message) { super(message); }
}
