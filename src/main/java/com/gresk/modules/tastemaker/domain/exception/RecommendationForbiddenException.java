package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class RecommendationForbiddenException extends ForbiddenException {
    public RecommendationForbiddenException(String message) {
        super("RECOMMENDATION_FORBIDDEN", message);
    }
}
