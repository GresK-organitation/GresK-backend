package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EarlyAccessAlreadyRedeemedException extends DomainException {
    public EarlyAccessAlreadyRedeemedException(String message) { super(message); }
}
