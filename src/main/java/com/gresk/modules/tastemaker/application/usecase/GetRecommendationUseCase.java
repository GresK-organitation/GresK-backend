package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetRecommendationUseCase {

    private final RecommendationRepository recommendationRepository;

    @Transactional(readOnly = true)
    public Recommendation execute(String recommendationId) {
        return recommendationRepository.findById(RecommendationId.of(recommendationId))
                .orElseThrow(() -> new RecommendationNotFoundException("Recommendation not found: " + recommendationId));
    }
}
