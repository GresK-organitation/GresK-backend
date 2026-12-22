package com.gresk.modules.tendencias.stats.application.query;

import com.gresk.shared.domain.PageQuery;

import java.time.Instant;

public record TrendingGenreQuery(Instant currentFrom, Instant currentTo,
                                  Instant previousFrom, Instant previousTo, int limit) {

    public TrendingGenreQuery {
        limit = PageQuery.limit(limit);
    }
}
