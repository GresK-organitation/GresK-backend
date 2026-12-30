package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las reseñas publicadas de un evento, la más reciente primero. */
public interface GetEventReviewsUseCase {

    PageResult<ReviewDetails> execute(UUID eventId, UUID viewerId, PageQuery page);
}
