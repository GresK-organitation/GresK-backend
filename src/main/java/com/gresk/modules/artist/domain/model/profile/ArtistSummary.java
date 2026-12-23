package com.gresk.modules.artist.domain.model.profile;

import java.time.Instant;

/**
 * Lectura agregada de la actividad de un artista con la promotora: próximo bolo,
 * último bolo y asuntos pendientes. No forma parte del aggregate Artist; se calcula
 * a partir de eventos, bookings, contratos y alertas.
 *
 * @param nextKind   "EVENT" (evento del marketplace) o "BOOKING" (hold/confirmado); null si no hay próximo bolo
 * @param nextRefId  id del evento o booking
 */
public record ArtistSummary(
        String  nextKind,
        String  nextRefId,
        String  nextTitle,
        String  nextCity,
        Instant nextDate,
        Instant lastEventDate,
        int     pendingDocAlerts,
        int     openContracts
) {
    public static ArtistSummary empty() {
        return new ArtistSummary(null, null, null, null, null, null, 0, 0);
    }
}
