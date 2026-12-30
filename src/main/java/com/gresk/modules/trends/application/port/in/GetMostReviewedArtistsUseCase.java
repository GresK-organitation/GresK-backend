package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.domain.model.ReviewedArtist;

import java.util.List;

/** Los artistas con más reseñas en un periodo. */
public interface GetMostReviewedArtistsUseCase {

    List<ReviewedArtist> execute(RankingQuery query);
}
