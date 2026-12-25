package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidRatingException extends BusinessRuleException {
    public InvalidRatingException(String message) {
        super("INVALID_RATING", message);
    }
}
