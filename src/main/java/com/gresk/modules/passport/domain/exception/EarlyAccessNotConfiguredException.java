package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EarlyAccessNotConfiguredException extends DomainException {
    public EarlyAccessNotConfiguredException(String message) { super(message); }
}
