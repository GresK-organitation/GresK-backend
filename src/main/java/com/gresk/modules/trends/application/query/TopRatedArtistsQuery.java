package com.gresk.modules.trends.application.query;

import com.gresk.shared.domain.PageQuery;

/**
 * @param minReviews con cuántas reseñas se empieza a tener en cuenta a un artista
 * @param limit      entre 1 y 100; lo que se salga se recorta
 */
public record TopRatedArtistsQuery(int minReviews, int limit) {

    public TopRatedArtistsQuery {
        minReviews = Math.max(minReviews, 1);
        limit = PageQuery.limit(limit);
    }
}
