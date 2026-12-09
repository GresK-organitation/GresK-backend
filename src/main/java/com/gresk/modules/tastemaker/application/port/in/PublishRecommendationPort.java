package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.PublishRecommendationCommand;
import com.gresk.modules.tastemaker.domain.model.Recommendation;

public interface PublishRecommendationPort {
    Recommendation execute(PublishRecommendationCommand command);
}
