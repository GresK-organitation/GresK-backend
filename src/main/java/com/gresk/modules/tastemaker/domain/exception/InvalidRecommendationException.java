package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidRecommendationException extends BusinessRuleException {
    public InvalidRecommendationException(String message) {
        super("INVALID_RECOMMENDATION", message);
    }
}
