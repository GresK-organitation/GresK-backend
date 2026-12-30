package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.Optional;

/** El historial de mediciones de Bandsintown. */
public interface ArtistTractionSnapshotRepository {

    void save(ArtistTractionSnapshot snapshot);

    /** Si ya hay una medición del artista en esa fecha. */
    boolean existsFor(ArtistId artistId, LocalDate date);

    Optional<ArtistTractionSnapshot> findLatestByArtistId(ArtistId artistId);

    /** Borra las mediciones anteriores a esa fecha y devuelve cuántas eran. */
    int deleteOlderThan(LocalDate cutoff);
}
