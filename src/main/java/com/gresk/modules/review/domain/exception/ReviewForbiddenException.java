package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ReviewForbiddenException extends ForbiddenException {
    public ReviewForbiddenException(String message) {
        super("REVIEW_FORBIDDEN", message);
    }
}
