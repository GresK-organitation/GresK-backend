package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EarlyAccessQuotaExceededException extends DomainException {
    public EarlyAccessQuotaExceededException(String message) { super(message); }
}
