package com.gresk.modules.event.domain.port.out;

import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/**
 * Condiciones de una búsqueda de eventos; las que son {@code null} no filtran.
 *
 * @param city          parte del nombre de la ciudad, sin distinguir mayúsculas
 * @param dateTo        excluida
 * @param minPrice      sobre el precio original, igual que {@code maxPrice}
 * @param artistIds     toca alguno de ellos
 * @param text          aparece en el título, la sala o la ciudad, o toca alguno de {@code textArtistIds}
 * @param textArtistIds artistas cuyo nombre contiene {@code text}
 */
public record EventFilter(Set<EventStatus> statuses, MusicGenre genre, String city, Instant dateFrom, Instant dateTo,
                          BigDecimal minPrice, BigDecimal maxPrice, Collection<UUID> artistIds, String text,
                          Collection<UUID> textArtistIds) {

    public static EventFilter byArtist(UUID artistId, Set<EventStatus> statuses, Instant dateFrom, Instant dateTo) {
        return new EventFilter(statuses, null, null, dateFrom, dateTo, null, null, Set.of(artistId), null, null);
    }
}
