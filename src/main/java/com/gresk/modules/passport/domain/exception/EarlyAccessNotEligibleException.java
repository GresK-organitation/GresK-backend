package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EarlyAccessNotEligibleException extends DomainException {
    public EarlyAccessNotEligibleException(String message) { super(message); }
}
