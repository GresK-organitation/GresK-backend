package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;

import java.util.List;
import java.util.Optional;

/** Lookup de solo lectura al módulo `event` para la actividad en vivo de un artista. */
public interface EventCatalogPort {
    Optional<UpcomingEventInfo> findNextUpcomingEvent(ArtistId artistId);
    /** Eventos ya celebrados del artista, más recientes primero. */
    List<PastEventInfo> findPastEvents(ArtistId artistId, int limit);
    boolean hasEverHadEvents(ArtistId artistId);
}
