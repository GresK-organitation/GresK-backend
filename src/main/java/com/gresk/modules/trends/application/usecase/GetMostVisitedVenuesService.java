package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetMostVisitedVenuesUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.VisitedVenue;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetMostVisitedVenuesService implements GetMostVisitedVenuesUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "mostVisitedVenues", cacheManager = "trendsCacheManager")
    public List<VisitedVenue> execute(RankingQuery query) {
        return trends.findMostVisitedVenues(query.period(), query.limit());
    }
}
