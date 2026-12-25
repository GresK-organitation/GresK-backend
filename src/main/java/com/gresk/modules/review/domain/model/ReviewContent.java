package com.gresk.modules.review.domain.model;

import com.gresk.shared.domain.valueobject.ImageUrl;

import java.util.Objects;

/** Lo que escribe y puede corregir quien valora. {@code photoUrl} es {@code null} si no hay foto. */
public record ReviewContent(DetailedRating rating, ReviewComment comment, ImageUrl photoUrl, ReviewCustomAttributes customAttributes) {

    public ReviewContent {
        Objects.requireNonNull(rating, "Una reseña necesita sus notas");
        if (comment == null) comment = ReviewComment.empty();
        if (photoUrl != null && photoUrl.isEmpty()) photoUrl = null;
        if (customAttributes == null) customAttributes = ReviewCustomAttributes.empty();
    }
}
