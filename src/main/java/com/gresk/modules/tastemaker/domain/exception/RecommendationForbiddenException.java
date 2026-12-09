package com.gresk.modules.tastemaker.domain.exception;

public class RecommendationForbiddenException extends RuntimeException {
    public RecommendationForbiddenException(String message) {
        super(message);
    }
}
