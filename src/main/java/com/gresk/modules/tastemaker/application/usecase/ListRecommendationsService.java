package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.ListOwnRecommendationsUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListPublishedRecommendationsUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListRecommendationsService implements ListPublishedRecommendationsUseCase, ListOwnRecommendationsUseCase {

    private final RecommendationRepository recommendations;
    private final TastemakerAccess access;

    @Override
    public PageResult<Recommendation> execute(UUID tastemakerId, PageQuery page) {
        return recommendations.findPublishedBy(List.of(TastemakerId.of(tastemakerId)), page);
    }

    @Override
    public PageResult<Recommendation> execute(UUID tastemakerId, UUID accountId, PageQuery page) {
        return recommendations.findByTastemaker(access.owned(tastemakerId, accountId).getId(), page);
    }
}
