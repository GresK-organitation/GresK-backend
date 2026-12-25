package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** Su nivel no llega o el acceso anticipado está desactivado. */
public class EarlyAccessNotEligibleException extends ForbiddenException {

    public EarlyAccessNotEligibleException() {
        super("EARLY_ACCESS_NOT_ELIGIBLE", "Tu nivel no llega para el acceso anticipado de este evento, o está desactivado.");
    }
}
