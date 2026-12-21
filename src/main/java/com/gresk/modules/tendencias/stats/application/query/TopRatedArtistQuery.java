package com.gresk.modules.tendencias.stats.application.query;

import com.gresk.shared.domain.PageQuery;

public record TopRatedArtistQuery(int minReviews, int limit) {

    public TopRatedArtistQuery {
        limit = PageQuery.limit(limit);
    }
}
