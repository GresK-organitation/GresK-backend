package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EarlyAccessAlreadyRedeemedException extends ConflictException {
    public EarlyAccessAlreadyRedeemedException(String message) { super("EARLY_ACCESS_ALREADY_REDEEMED", message); }
}
