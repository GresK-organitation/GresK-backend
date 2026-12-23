package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.Optional;

public interface ArtistTractionSnapshotRepository {
    void save(ArtistTractionSnapshot snapshot);
    void deleteOlderThan(LocalDate cutoff);
    Optional<ArtistTractionSnapshot> findLatestByArtistId(ArtistId artistId);
}
