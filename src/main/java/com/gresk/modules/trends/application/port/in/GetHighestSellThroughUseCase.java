package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.SoldEvent;

import java.util.List;

/** Los conciertos de un periodo que más se han llenado. */
public interface GetHighestSellThroughUseCase {

    List<SoldEvent> execute(RankingQuery query);
}
