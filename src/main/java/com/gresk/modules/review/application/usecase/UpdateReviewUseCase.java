package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.review.application.port.in.UpdateReviewPort;
import com.gresk.modules.review.domain.exception.ReviewForbiddenException;
import com.gresk.modules.review.domain.exception.ReviewNotFoundException;
import com.gresk.modules.review.domain.model.AttendanceVerification;
import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewComment;
import com.gresk.modules.review.domain.model.ReviewCustomAttributes;
import com.gresk.modules.review.domain.port.out.ArtistRatingPort;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.ImageUrl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateReviewUseCase implements UpdateReviewPort {

    private final ReviewRepository reviewRepository;
    private final EventRatingApi   eventRatings;
    private final ArtistRatingPort artistRatingPort;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Review execute(UpdateReviewCommand command) {
        ReviewId reviewId = ReviewId.of(command.reviewId());
        UserId   userId   = UserId.from(command.userId());

        // 1. Load and validate ownership
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(
                        "Review not found: " + command.reviewId()));

        if (!review.getUserId().equals(userId)) {
            throw new ReviewForbiddenException("Review does not belong to this user");
        }

        EventId eventId = review.getEventId();

        // 2. Update the aggregate
        DetailedRating newRating = DetailedRating.of(
                command.artistRating(),   command.soundRating(),
                command.ambienceRating(), command.venueRating(),
                command.setlistRating()
        );
        ReviewComment newComment  = ReviewComment.of(command.comment());
        ImageUrl      newPhotoUrl = (command.photoUrl() != null && !command.photoUrl().isBlank())
                ? ImageUrl.of(command.photoUrl()) : null;

        EventRatingApi.Scores before = ReviewScores.of(review);
        review.update(newRating, newComment, newPhotoUrl,
                ReviewCustomAttributes.of(command.customAttributes()));
        reviewRepository.save(review);

        // 3. Solo las verificadas cuentan en las medias, igual que al enviarla
        if (review.getAttendanceVerification() == AttendanceVerification.TICKET_VERIFIED) {
            eventRatings.changeRating(eventId.value(), before, ReviewScores.of(review));
            artistRatingPort.recalculateForEvent(eventId);
        }
        return review;
    }
}
