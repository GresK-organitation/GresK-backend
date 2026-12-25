package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.TrendingGenresQuery;
import com.gresk.modules.trends.domain.model.GenreTrend;

import java.util.List;

/** Los géneros cuya oferta de conciertos más crece de un periodo a otro. */
public interface GetTrendingGenresUseCase {

    List<GenreTrend> execute(TrendingGenresQuery query);
}
