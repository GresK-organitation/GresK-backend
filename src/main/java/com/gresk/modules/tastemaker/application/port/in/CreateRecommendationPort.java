package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.domain.model.Recommendation;

public interface CreateRecommendationPort {
    Recommendation execute(CreateRecommendationCommand command);
}
