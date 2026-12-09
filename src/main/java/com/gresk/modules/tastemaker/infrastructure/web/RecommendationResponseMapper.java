package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import org.springframework.stereotype.Component;

@Component
public class RecommendationResponseMapper {

    public RecommendationResponse toResponse(Recommendation recommendation) {
        return new RecommendationResponse(
                recommendation.getId().toString(),
                recommendation.getTastemakerId().toString(),
                recommendation.getTargetType().name(),
                recommendation.getTargetId().toString(),
                recommendation.getNote(),
                recommendation.getSponsorship().sponsored(),
                recommendation.getSponsorship().sponsorName(),
                recommendation.getStatus().name(),
                recommendation.isConflictOfInterest(),
                recommendation.getPublishedAt() != null ? recommendation.getPublishedAt().toString() : null
        );
    }
}
