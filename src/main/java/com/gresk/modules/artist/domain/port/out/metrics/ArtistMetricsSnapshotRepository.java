package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.Optional;

public interface ArtistMetricsSnapshotRepository {

    void save(ArtistMetricsSnapshot snapshot);

    void deleteOlderThan(LocalDate cutoff);

    Optional<ArtistMetricsSnapshot> findLatestByArtistId(ArtistId artistId);
}
