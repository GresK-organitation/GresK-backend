package com.gresk.modules.review.domain.model;

import com.gresk.shared.domain.exception.ValidationException;

/** El texto de una reseña: opcional y de 300 caracteres como mucho. */
public record ReviewComment(String value) {

    private static final int MAX_LENGTH = 300;

    public ReviewComment {
        if (value != null && value.length() > MAX_LENGTH) {
            throw new ValidationException("REVIEW_COMMENT_TOO_LONG", "El comentario admite hasta " + MAX_LENGTH + " caracteres.");
        }
        value = value == null || value.isBlank() ? null : value.strip();
    }

    public static ReviewComment empty() {
        return new ReviewComment(null);
    }

    public boolean isEmpty() {
        return value == null;
    }
}
