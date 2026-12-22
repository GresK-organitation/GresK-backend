package com.gresk.modules.tendencias.stats.application.query;

import com.gresk.shared.domain.PageQuery;

import java.time.Instant;

public record MostDiscussedEventQuery(Instant from, Instant to, int limit) {

    public MostDiscussedEventQuery {
        limit = PageQuery.limit(limit);
    }
}
