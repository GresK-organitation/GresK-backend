package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ReviewAlreadyExistsException extends ConflictException {
    public ReviewAlreadyExistsException(String message) {
        super("REVIEW_ALREADY_EXISTS", message);
    }
}
