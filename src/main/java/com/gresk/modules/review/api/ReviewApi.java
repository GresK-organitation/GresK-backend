package com.gresk.modules.review.api;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** Lo que otros módulos pueden consultar de las reseñas. */
public interface ReviewApi {

    boolean exists(UUID reviewId);

    /** Medias de las reseñas publicadas y verificadas de todos los conciertos de un artista. */
    ArtistRatingsView getArtistRatings(UUID artistId);

    /** Nota global de cada evento con sus reseñas publicadas y verificadas. Los eventos sin reseñas no aparecen. */
    Map<UUID, EventRatingView> getEventRatings(Collection<UUID> eventIds);
}
