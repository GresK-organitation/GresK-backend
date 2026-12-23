package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** La recomendación es de otro creador. */
public class RecommendationForbiddenException extends ForbiddenException {

    public RecommendationForbiddenException() {
        super("RECOMMENDATION_FORBIDDEN", "Esta recomendación no es tuya.");
    }
}
