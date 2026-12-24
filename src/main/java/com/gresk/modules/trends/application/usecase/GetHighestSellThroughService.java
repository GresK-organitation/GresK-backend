package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetHighestSellThroughUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetHighestSellThroughService implements GetHighestSellThroughUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "highestSellThrough", cacheManager = "trendsCacheManager")
    public List<SoldEvent> execute(RankingQuery query) {
        return trends.findHighestSellThrough(query.period(), query.limit());
    }
}
