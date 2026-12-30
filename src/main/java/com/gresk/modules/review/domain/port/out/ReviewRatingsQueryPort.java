package com.gresk.modules.review.domain.port.out;

import com.gresk.modules.review.domain.model.ReviewRatings;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;

import java.util.Collection;
import java.util.Map;

/** Medias de grupos de reseñas, calculadas en la base de datos. Solo cuentan las verificadas: las de quien entró. */
public interface ReviewRatingsQueryPort {

    /** Reseñas publicadas de los conciertos de un artista. Sin reseñas, todo a cero. */
    ReviewRatings ofArtist(ArtistId artistId);

    /** Reseñas publicadas de cada evento. Los que no tienen no aparecen. */
    Map<EventId, ReviewRatings> ofEvents(Collection<EventId> eventIds);

    /** La nota que se enseña en la ficha del artista: también cuentan las ocultas. */
    double averageArtistRating(ArtistId artistId);
}
