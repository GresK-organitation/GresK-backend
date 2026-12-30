package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.command.UpdateReviewCommand;
import com.gresk.modules.review.application.dto.ReviewDetails;

/** Corrige una reseña propia. */
public interface UpdateReviewUseCase {

    ReviewDetails execute(UpdateReviewCommand command);
}
