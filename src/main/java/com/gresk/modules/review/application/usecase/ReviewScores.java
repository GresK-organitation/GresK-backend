package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;

/** Las notas de una valoración, como las espera el módulo de eventos. */
final class ReviewScores {

    private ReviewScores() {}

    static EventRatingApi.Scores of(Review review) {
        DetailedRating rating = review.getDetailedRating();
        return new EventRatingApi.Scores(review.getOverallRating().value(), rating.artistRating().value(), rating.soundRating().value(),
                rating.ambienceRating().value(), rating.venueRating().value(), rating.setlistRating().value());
    }
}
