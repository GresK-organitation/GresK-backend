package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class EarlyAccessNotEligibleException extends ForbiddenException {
    public EarlyAccessNotEligibleException(String message) { super("EARLY_ACCESS_NOT_ELIGIBLE", message); }
}
