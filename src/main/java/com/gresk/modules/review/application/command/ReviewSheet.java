package com.gresk.modules.review.application.command;

import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.ReviewComment;
import com.gresk.modules.review.domain.model.ReviewContent;
import com.gresk.modules.review.domain.model.ReviewCustomAttributes;
import com.gresk.shared.domain.valueobject.ImageUrl;

import java.util.Map;

/** Lo que se rellena al valorar. Solo las notas son obligatorias. */
public record ReviewSheet(int artistRating, int soundRating, int ambienceRating, int venueRating, int setlistRating,
                          String comment, String photoUrl, Map<String, String> customAttributes) {

    public ReviewContent toContent() {
        return new ReviewContent(DetailedRating.of(artistRating, soundRating, ambienceRating, venueRating, setlistRating),
                new ReviewComment(comment), ImageUrl.of(photoUrl), ReviewCustomAttributes.of(customAttributes));
    }
}
