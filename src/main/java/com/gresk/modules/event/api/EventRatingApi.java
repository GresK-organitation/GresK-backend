package com.gresk.modules.event.api;

import java.util.UUID;

/**
 * Medias de valoración de un evento. Bloquean el evento hasta el final de la transacción de quien llama: dos valoraciones a la vez
 * se cuentan las dos.
 */
public interface EventRatingApi {

    void addRating(UUID eventId, Scores scores);

    /** Alguien ha corregido una valoración que ya contaba. */
    void changeRating(UUID eventId, Scores before, Scores after);

    /** De 1 a 5. */
    record Scores(int overall, int artist, int sound, int ambience, int venue, int setlist) {}
}
