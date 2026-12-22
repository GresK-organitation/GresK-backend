package com.gresk.modules.tendencias.stats.application.query;

import com.gresk.shared.domain.PageQuery;

import java.time.Instant;

public record HighestSellThroughQuery(Instant from, Instant to, int limit) {

    public HighestSellThroughQuery {
        limit = PageQuery.limit(limit);
    }
}
