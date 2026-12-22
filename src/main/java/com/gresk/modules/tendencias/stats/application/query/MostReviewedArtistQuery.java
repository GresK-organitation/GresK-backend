package com.gresk.modules.tendencias.stats.application.query;

import com.gresk.shared.domain.PageQuery;

import java.time.Instant;

public record MostReviewedArtistQuery(Instant from, Instant to, int limit) {

    public MostReviewedArtistQuery {
        limit = PageQuery.limit(limit);
    }
}
