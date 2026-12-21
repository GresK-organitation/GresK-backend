package com.gresk.modules.discovery.domain.port.out;

import com.gresk.shared.domain.id.ArtistId;

import java.util.Collection;
import java.util.Map;

/** Lookup de solo lectura de las notas de reseña de un artista. */
public interface ArtistRatingPort {
    ArtistRatingBreakdown findBreakdown(ArtistId artistId);

    /** Notas por evento (clave = eventId); los eventos sin reseñas no aparecen. */
    Map<String, EventRatingSummary> findEventRatings(Collection<String> eventIds);
}
