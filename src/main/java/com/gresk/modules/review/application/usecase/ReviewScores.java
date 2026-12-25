package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;

/** Las notas de una reseña, como las espera el módulo de eventos. */
final class ReviewScores {

    private ReviewScores() {}

    static EventRatingApi.Scores of(Review review) {
        DetailedRating rating = review.getContent().rating();
        return new EventRatingApi.Scores(rating.overall().value(), rating.artist().value(), rating.sound().value(),
                rating.ambience().value(), rating.venue().value(), rating.setlist().value());
    }
}
