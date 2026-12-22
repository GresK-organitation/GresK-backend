package com.gresk.modules.promoter.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.PromoterId;

public class PromoterNotFoundException extends NotFoundException {

    public PromoterNotFoundException(PromoterId id) {
        super("PROMOTER_NOT_FOUND", "Promoter not found: " + id.value());
    }
}
