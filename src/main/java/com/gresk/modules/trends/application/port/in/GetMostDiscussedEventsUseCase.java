package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.DiscussedEvent;

import java.util.List;

/** Los conciertos con más reseñas en un periodo. */
public interface GetMostDiscussedEventsUseCase {

    List<DiscussedEvent> execute(RankingQuery query);
}
