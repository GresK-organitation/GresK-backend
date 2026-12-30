package com.gresk.modules.trends.application.query;

import com.gresk.modules.trends.domain.model.Period;
import com.gresk.shared.domain.PageQuery;

/** @param limit entre 1 y 100; lo que se salga se recorta */
public record RankingQuery(Period period, int limit) {

    public RankingQuery {
        limit = PageQuery.limit(limit);
    }
}
