package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Una opción sin caducidad, o con una que ya ha pasado. */
public class HoldExpirationRequiredException extends BusinessRuleException {

    public HoldExpirationRequiredException() {
        super("HOLD_EXPIRATION_REQUIRED", "Una opción necesita una fecha de caducidad futura");
    }
}
