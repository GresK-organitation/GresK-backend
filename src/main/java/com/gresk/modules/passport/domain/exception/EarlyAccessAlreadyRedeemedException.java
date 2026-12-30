package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Ya había canjeado el acceso anticipado de ese evento. */
public class EarlyAccessAlreadyRedeemedException extends ConflictException {

    public EarlyAccessAlreadyRedeemedException() {
        super("EARLY_ACCESS_ALREADY_REDEEMED", "Ya has canjeado el acceso anticipado de este evento.");
    }
}
