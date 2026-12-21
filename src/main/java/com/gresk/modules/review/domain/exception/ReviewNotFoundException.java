package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ReviewNotFoundException extends NotFoundException {
    public ReviewNotFoundException(String message) {
        super("REVIEW_NOT_FOUND", message);
    }
}
