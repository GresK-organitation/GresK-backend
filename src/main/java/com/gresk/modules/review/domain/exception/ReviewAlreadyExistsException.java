package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ReviewAlreadyExistsException extends ConflictException {

    public ReviewAlreadyExistsException() {
        super("REVIEW_ALREADY_EXISTS", "Ya has valorado este concierto.");
    }
}
