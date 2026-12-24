package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetMostDiscussedEventsUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetMostDiscussedEventsService implements GetMostDiscussedEventsUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "mostDiscussedEvents", cacheManager = "trendsCacheManager")
    public List<DiscussedEvent> execute(RankingQuery query) {
        return trends.findMostDiscussedEvents(query.period(), query.limit());
    }
}
