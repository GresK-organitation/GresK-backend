package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class RecommendationNotFoundException extends NotFoundException {
    public RecommendationNotFoundException(String message) {
        super("RECOMMENDATION_NOT_FOUND", message);
    }
}
