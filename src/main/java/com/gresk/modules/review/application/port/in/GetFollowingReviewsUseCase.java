package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.FollowingReview;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las reseñas de la gente a la que sigue una persona, la más reciente primero. No hace falta haber ido al mismo concierto. */
public interface GetFollowingReviewsUseCase {

    PageResult<FollowingReview> execute(UUID userId, PageQuery page);
}
