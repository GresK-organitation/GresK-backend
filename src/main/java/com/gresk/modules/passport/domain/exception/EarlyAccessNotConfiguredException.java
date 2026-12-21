package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EarlyAccessNotConfiguredException extends NotFoundException {
    public EarlyAccessNotConfiguredException(String message) { super("EARLY_ACCESS_NOT_CONFIGURED", message); }
}
