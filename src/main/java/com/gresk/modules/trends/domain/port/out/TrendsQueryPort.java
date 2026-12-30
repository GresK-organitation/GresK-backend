package com.gresk.modules.trends.domain.port.out;

import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.model.GenreCount;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.model.VisitedVenue;

import java.util.List;

/**
 * Las cifras de las clasificaciones públicas, calculadas al momento sobre conciertos, reseñas y entradas. Solo cuentan los conciertos
 * anunciados (también los agotados y los terminados), las reseñas publicadas y las entradas vendidas, usadas o no. A igualdad, el
 * orden es siempre el mismo.
 */
public interface TrendsQueryPort {

    /** Por nota media, contando toda su historia. Sin los artistas que su promotora ha ocultado en Explora. */
    List<RatedArtist> findTopRatedArtists(int minReviews, int limit);

    /** Por reseñas escritas en el periodo. Sin los artistas que su promotora ha ocultado en Explora. */
    List<ReviewedArtist> findMostReviewedArtists(Period period, int limit);

    /** Por entradas vendidas para los conciertos del periodo. */
    List<VisitedVenue> findMostVisitedVenues(Period period, int limit);

    /** Por reseñas escritas en el periodo. */
    List<DiscussedEvent> findMostDiscussedEvents(Period period, int limit);

    /** Por la parte del aforo vendida en los conciertos del periodo. */
    List<SoldEvent> findHighestSellThrough(Period period, int limit);

    /** Los conciertos del periodo por género. Uno con varios géneros cuenta en todos. */
    List<GenreCount> countEventsByGenre(Period period);
}
