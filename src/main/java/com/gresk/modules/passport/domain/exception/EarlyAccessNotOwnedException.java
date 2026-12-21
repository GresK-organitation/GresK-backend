package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class EarlyAccessNotOwnedException extends ForbiddenException {
    public EarlyAccessNotOwnedException(String message) { super("EVENT_FORBIDDEN", message); }
}
