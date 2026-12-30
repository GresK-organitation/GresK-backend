package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;

import java.util.UUID;

/** Un creador retira una recomendación suya publicada. */
public interface RetractRecommendationUseCase {

    Recommendation execute(UUID recommendationId, UUID accountId);
}
