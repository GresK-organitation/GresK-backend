package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ReviewAlreadyLikedException extends ConflictException {
    public ReviewAlreadyLikedException(String message) {
        super("REVIEW_ALREADY_LIKED", message);
    }
}
