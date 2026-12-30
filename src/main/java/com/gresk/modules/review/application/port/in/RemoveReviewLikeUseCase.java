package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.ReviewDetails;

import java.util.UUID;

/** Quita el «me gusta». Si no lo había, no hace nada. */
public interface RemoveReviewLikeUseCase {

    ReviewDetails unlike(UUID reviewId, UUID userId);
}
