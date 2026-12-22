package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.command.SubmitReviewCommand;
import com.gresk.modules.review.application.dto.ReviewDetails;

/** Valora un concierto para el que se tiene una entrada pagada. Suma puntos de fidelidad. */
public interface SubmitReviewUseCase {

    ReviewDetails execute(SubmitReviewCommand command);
}
