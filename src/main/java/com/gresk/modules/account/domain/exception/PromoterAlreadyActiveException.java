package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class PromoterAlreadyActiveException extends ConflictException {
    public PromoterAlreadyActiveException(String message) {
        super("PROMOTER_ALREADY_ACTIVE", message);
    }
}
