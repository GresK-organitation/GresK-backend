package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.GetRecommendationUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetRecommendationService implements GetRecommendationUseCase {

    private final TastemakerAccess access;

    @Override
    public Recommendation execute(UUID recommendationId, UUID viewerId) {
        return access.visible(recommendationId, viewerId);
    }
}
