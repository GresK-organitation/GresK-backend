package com.gresk.modules.review.application.usecase;

import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.AddReviewLikeUseCase;
import com.gresk.modules.review.application.port.in.RemoveReviewLikeUseCase;
import com.gresk.modules.review.domain.exception.ReviewAlreadyLikedException;
import com.gresk.modules.review.domain.exception.ReviewNotFoundException;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Los «me gusta» se apuntan sin tocar la reseña: que dos personas coincidan no provoca un conflicto. */
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewLikesService implements AddReviewLikeUseCase, RemoveReviewLikeUseCase {

    private final ReviewRepository reviews;
    private final ReviewDetailsAssembler details;

    @Override
    public ReviewDetails like(UUID reviewId, UUID userId) {
        Review review = find(reviewId);
        if (!reviews.addLike(review.getId(), UserId.of(userId))) throw new ReviewAlreadyLikedException();
        return details.of(review, userId);
    }

    @Override
    public ReviewDetails unlike(UUID reviewId, UUID userId) {
        Review review = find(reviewId);
        reviews.removeLike(review.getId(), UserId.of(userId));
        return details.of(review, userId);
    }

    private Review find(UUID reviewId) {
        return reviews.findById(new ReviewId(reviewId)).orElseThrow(ReviewNotFoundException::new);
    }
}
