package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class HoldExpirationRequiredException extends BusinessRuleException {
    public HoldExpirationRequiredException() {
        super("HOLD_EXPIRATION_REQUIRED", "A hold (HOLD_1/HOLD_2) requires a future holdExpiresAt");
    }
}
