package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.domain.model.Recommendation;

/** Un creador en activo escribe una recomendación, que nace en borrador. */
public interface CreateRecommendationUseCase {

    Recommendation execute(CreateRecommendationCommand command);
}
