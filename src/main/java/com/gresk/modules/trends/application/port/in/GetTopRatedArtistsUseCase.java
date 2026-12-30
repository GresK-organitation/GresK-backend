package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.domain.model.RatedArtist;

import java.util.List;

/** Los artistas mejor valorados en directo. */
public interface GetTopRatedArtistsUseCase {

    List<RatedArtist> execute(TopRatedArtistsQuery query);
}
