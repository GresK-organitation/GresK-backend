package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetMostReviewedArtistsUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetMostReviewedArtistsService implements GetMostReviewedArtistsUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "mostReviewedArtists", cacheManager = "trendsCacheManager")
    public List<ReviewedArtist> execute(RankingQuery query) {
        return trends.findMostReviewedArtists(query.period(), query.limit());
    }
}
