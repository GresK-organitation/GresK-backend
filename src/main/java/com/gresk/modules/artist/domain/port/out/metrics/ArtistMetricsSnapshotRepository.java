package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.SpotifyTrend;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** El historial de mediciones de Spotify. */
public interface ArtistMetricsSnapshotRepository {

    void save(ArtistMetricsSnapshot snapshot);

    /** Si ya hay una medición del artista en esa fecha. */
    boolean existsFor(ArtistId artistId, LocalDate date);

    Optional<ArtistMetricsSnapshot> findLatestByArtistId(ArtistId artistId);

    /** Artistas con perfil de Spotify y alguno de esos géneros, los dados de alta más recientemente primero. */
    List<SpotifyTrend> findTrends(Set<MusicGenre> genres, int limit);

    /** Borra las mediciones anteriores a esa fecha y devuelve cuántas eran. */
    int deleteOlderThan(LocalDate cutoff);
}
