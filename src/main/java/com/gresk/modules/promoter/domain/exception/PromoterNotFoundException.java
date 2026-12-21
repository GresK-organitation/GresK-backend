package com.gresk.modules.promoter.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class PromoterNotFoundException extends NotFoundException {
    public PromoterNotFoundException(String promoterId) {
        super("PROMOTER_NOT_FOUND", "Promoter not found: " + promoterId);
    }
}
