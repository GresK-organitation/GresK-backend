package com.gresk.modules.review.domain.model;

import com.gresk.modules.review.domain.exception.InvalidRatingException;

/** Una nota de 1 a 5. */
public record Rating(int value) {

    public Rating {
        if (value < 1 || value > 5) throw new InvalidRatingException("La nota va de 1 a 5");
    }
}
