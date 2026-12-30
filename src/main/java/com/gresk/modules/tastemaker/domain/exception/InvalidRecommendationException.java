package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El texto, el patrocinio o el estado de la recomendación no lo permiten. */
public class InvalidRecommendationException extends BusinessRuleException {

    public InvalidRecommendationException(String message) {
        super("INVALID_RECOMMENDATION", message);
    }
}
