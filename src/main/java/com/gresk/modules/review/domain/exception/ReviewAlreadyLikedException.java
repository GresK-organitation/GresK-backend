package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ReviewAlreadyLikedException extends ConflictException {

    public ReviewAlreadyLikedException() {
        super("REVIEW_ALREADY_LIKED", "Ya te gusta esta reseña.");
    }
}
