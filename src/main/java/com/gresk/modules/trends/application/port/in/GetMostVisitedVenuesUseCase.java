package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.VisitedVenue;

import java.util.List;

/** Las salas que más entradas venden para los conciertos de un periodo. */
public interface GetMostVisitedVenuesUseCase {

    List<VisitedVenue> execute(RankingQuery query);
}
