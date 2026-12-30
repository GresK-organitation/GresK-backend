package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.RetractRecommendationUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RetractRecommendationService implements RetractRecommendationUseCase {

    private final RecommendationRepository recommendations;
    private final TastemakerAccess access;

    @Override
    public Recommendation execute(UUID recommendationId, UUID accountId) {
        Recommendation recommendation = access.ownedRecommendation(recommendationId, accountId).recommendation();
        recommendation.retract();
        return recommendations.save(recommendation);
    }
}
