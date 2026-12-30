package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;

import java.util.UUID;

/** Un fan abre una recomendación. */
public interface GetRecommendationUseCase {

    Recommendation execute(UUID recommendationId, UUID viewerId);
}
