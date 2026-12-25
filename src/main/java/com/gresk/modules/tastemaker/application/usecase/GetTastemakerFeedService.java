package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.GetTastemakerFeedUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTastemakerFeedService implements GetTastemakerFeedUseCase {

    private static final int MAX_FOLLOWED = 500;

    private final TastemakerFollowerRepository followers;
    private final RecommendationRepository recommendations;

    @Override
    public PageResult<Recommendation> execute(UUID userId, PageQuery page) {
        List<TastemakerId> followed = followers.findFollowed(UserId.of(userId), PageQuery.first(MAX_FOLLOWED)).content();
        return followed.isEmpty() ? new PageResult<>(List.of(), page, 0) : recommendations.findPublishedBy(followed, page);
    }
}
