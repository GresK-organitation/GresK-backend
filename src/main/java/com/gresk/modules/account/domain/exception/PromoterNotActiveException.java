package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class PromoterNotActiveException extends ConflictException {
    public PromoterNotActiveException(String message) {
        super("ACCOUNT_ALREADY_SUSPENDED", message);
    }
}
