package com.gresk.modules.promoter.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

import java.util.UUID;

public class PromoterNotActiveException extends ForbiddenException {

    public PromoterNotActiveException(UUID promoterId) {
        super("PROMOTER_NOT_ACTIVE", "Promoter account is not active: " + promoterId);
    }
}
