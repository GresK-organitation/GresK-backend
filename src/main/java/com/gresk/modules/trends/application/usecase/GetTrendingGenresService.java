package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetTrendingGenresUseCase;
import com.gresk.modules.trends.application.query.TrendingGenresQuery;
import com.gresk.modules.trends.domain.model.GenreTrend;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTrendingGenresService implements GetTrendingGenresUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "trendingGenres", cacheManager = "trendsCacheManager")
    public List<GenreTrend> execute(TrendingGenresQuery query) {
        return GenreTrend.rank(trends.countEventsByGenre(query.current()),
                trends.countEventsByGenre(query.previous()), query.limit());
    }
}
