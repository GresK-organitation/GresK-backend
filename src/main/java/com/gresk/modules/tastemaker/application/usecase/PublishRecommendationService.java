package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.PublishRecommendationUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PublishRecommendationService implements PublishRecommendationUseCase {

    private final RecommendationRepository recommendations;
    private final TastemakerAccess access;
    private final ConflictOfInterest conflict;

    @Override
    public Recommendation execute(UUID recommendationId, UUID accountId) {
        TastemakerAccess.Owned owned = access.ownedRecommendation(recommendationId, accountId);
        TastemakerAccess.requireActive(owned.tastemaker());
        Recommendation recommendation = owned.recommendation();
        recommendation.publish(conflict.appliesTo(recommendation, owned.tastemaker()));
        return recommendations.save(recommendation);
    }
}
