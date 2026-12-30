package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.review.application.command.UpdateReviewCommand;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.UpdateReviewUseCase;
import com.gresk.modules.review.domain.exception.ReviewNotFoundException;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.id.ReviewId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateReviewService implements UpdateReviewUseCase {

    private final ReviewRepository reviews;
    private final EventRatingApi eventRatings;
    private final ArtistRatings artistRatings;
    private final ReviewDetailsAssembler details;

    @Override
    public ReviewDetails execute(UpdateReviewCommand command) {
        Review review = reviews.findById(new ReviewId(command.reviewId()))
                .filter(found -> found.getUserId().value().equals(command.userId()))
                .orElseThrow(ReviewNotFoundException::new);
        EventRatingApi.Scores before = ReviewScores.of(review);
        review.update(command.sheet().toContent());
        reviews.save(review);

        if (review.isVerified()) {
            eventRatings.changeRating(review.getEventId().value(), before, ReviewScores.of(review));
            artistRatings.recalculateFor(review.getEventId());
        }
        return details.of(review, command.userId());
    }
}
