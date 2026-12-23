package com.gresk.modules.artist.domain.model.profile;

import java.time.Instant;
import java.util.UUID;

/**
 * El próximo concierto de un artista: un evento o, si todavía no lo hay, una reserva de fecha.
 *
 * @param title el del evento o, en una reserva, el nombre de la sala
 * @param refId id del evento o de la reserva
 */
public record NextGig(Kind kind, UUID refId, String title, String city, Instant date) {

    public enum Kind { EVENT, BOOKING }
}
