package com.gresk.modules.tastemaker.domain.exception;

public class InvalidRecommendationException extends RuntimeException {
    public InvalidRecommendationException(String message) {
        super(message);
    }
}
