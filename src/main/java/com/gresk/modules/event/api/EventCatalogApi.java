package com.gresk.modules.event.api;

import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Consultas de conciertos para descubrir y para el historial de un artista. */
public interface EventCatalogApi {

    /**
     * Los próximos conciertos con alguno de esos géneros, del más cercano al más lejano.
     *
     * @param city {@code null} para no filtrar por ciudad
     */
    List<UpcomingEventView> findUpcoming(String city, Set<MusicGenre> genres, int limit);

    /** De esos artistas, los que tocan en esa ciudad entre las dos fechas. */
    Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to);

    /** El próximo concierto publicado del artista. */
    Optional<EventView> findNextOfArtist(UUID artistId);

    /** Los conciertos del artista que ya han empezado, sin borradores ni cancelados, los más recientes primero. */
    List<EventView> findPastOfArtist(UUID artistId, int limit);

    /** Los conciertos del artista marcados como terminados, los más recientes primero. */
    List<EventView> findFinishedOfArtist(UUID artistId, int limit);

    /** Si el artista ha estado alguna vez en un cartel, aunque sea de un borrador. */
    boolean hasEvents(UUID artistId);
}
