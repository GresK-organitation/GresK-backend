package com.gresk.modules.trends.application.query;

import com.gresk.modules.trends.domain.model.Period;
import com.gresk.shared.domain.PageQuery;

/**
 * @param previous con qué se compara {@code current}
 * @param limit    entre 1 y 100; lo que se salga se recorta
 */
public record TrendingGenresQuery(Period current, Period previous, int limit) {

    public TrendingGenresQuery {
        limit = PageQuery.limit(limit);
    }
}
