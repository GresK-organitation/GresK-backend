package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.ReviewDetails;

import java.util.UUID;

/** Marca que una reseña gusta, una vez por persona. */
public interface AddReviewLikeUseCase {

    ReviewDetails like(UUID reviewId, UUID userId);
}
