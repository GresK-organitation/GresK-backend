package com.gresk.modules.promoter.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class PromoterNotActiveException extends ForbiddenException {
    public PromoterNotActiveException(String message) {
        super("PROMOTER_NOT_ACTIVE", message);
    }
}
