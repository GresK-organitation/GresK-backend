package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EarlyAccessNotOwnedException extends DomainException {
    public EarlyAccessNotOwnedException(String message) { super(message); }
}
