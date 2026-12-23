package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;

import java.util.UUID;

/** Un creador publica una recomendación suya; aquí se calcula si tiene conflicto de interés. */
public interface PublishRecommendationUseCase {

    Recommendation execute(UUID recommendationId, UUID accountId);
}
