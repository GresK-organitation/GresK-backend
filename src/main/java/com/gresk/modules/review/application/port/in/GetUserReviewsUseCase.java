package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las reseñas que ha escrito una persona, la más reciente primero. */
public interface GetUserReviewsUseCase {

    PageResult<ReviewDetails> execute(UUID userId, PageQuery page);
}
