package com.gresk.modules.event.api;

import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Consulta de conciertos publicados. */
public interface EventCatalogApi {

    /**
     * Los próximos conciertos con alguno de esos géneros, del más cercano al más lejano.
     *
     * @param city {@code null} para no filtrar por ciudad
     */
    List<UpcomingEventView> findUpcoming(String city, Set<MusicGenre> genres, int limit);

    /** De esos artistas, los que tocan en esa ciudad entre las dos fechas. */
    Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to);
}
