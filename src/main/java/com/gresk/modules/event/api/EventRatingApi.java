package com.gresk.modules.event.api;

import java.util.UUID;

/** Medias de valoración de un evento, que calcula el módulo de reseñas. */
public interface EventRatingApi {

    /** Suma una valoración a las medias del evento. */
    void addRating(UUID eventId, int artist, int sound, int ambience, int venue, int setlist, int overall);

    /** Sustituye las medias por otras recalculadas (al editar una reseña). */
    void replaceStats(UUID eventId, int reviewCount, double avgOverall, double avgArtist, double avgSound,
                      double avgAmbience, double avgVenue, double avgSetlist);
}
