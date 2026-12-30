package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.GetTopRatedArtistsUseCase;
import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTopRatedArtistsService implements GetTopRatedArtistsUseCase {

    private final TrendsQueryPort trends;

    @Override
    @Cacheable(cacheNames = "topRatedArtists", cacheManager = "trendsCacheManager")
    public List<RatedArtist> execute(TopRatedArtistsQuery query) {
        return trends.findTopRatedArtists(query.minReviews(), query.limit());
    }
}
