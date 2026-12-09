package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.RetractRecommendationCommand;
import com.gresk.modules.tastemaker.domain.model.Recommendation;

public interface RetractRecommendationPort {
    Recommendation execute(RetractRecommendationCommand command);
}
