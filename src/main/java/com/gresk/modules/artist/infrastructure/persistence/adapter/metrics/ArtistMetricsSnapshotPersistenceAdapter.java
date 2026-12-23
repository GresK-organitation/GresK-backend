package com.gresk.modules.artist.infrastructure.persistence.adapter.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.ArtistMetricsSnapshotEntity;
import com.gresk.modules.artist.infrastructure.persistence.repository.metrics.ArtistMetricsSnapshotJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ArtistMetricsSnapshotPersistenceAdapter implements ArtistMetricsSnapshotRepository {

    private final ArtistMetricsSnapshotJpaRepository jpaRepository;

    @Override
    @Transactional
    public void save(ArtistMetricsSnapshot snapshot) {
        jpaRepository.save(toEntity(snapshot));
    }

    @Override
    @Transactional
    public void deleteOlderThan(LocalDate cutoff) {
        jpaRepository.deleteBySnapshotDateBefore(cutoff);
    }

    @Override
    public Optional<ArtistMetricsSnapshot> findLatestByArtistId(ArtistId artistId) {
        return jpaRepository.findFirstByArtistIdOrderBySnapshotDateDesc(artistId.value())
                .map(this::toDomain);
    }

    private ArtistMetricsSnapshot toDomain(ArtistMetricsSnapshotEntity e) {
        return new ArtistMetricsSnapshot(
                e.getId(), ArtistId.of(e.getArtistId()), e.getSnapshotDate(),
                e.getSpotifyPopularity(), e.getSpotifyFollowers(),
                e.getLastReleaseDate(), e.getTotalReleases(), e.getCreatedAt()
        );
    }

    private ArtistMetricsSnapshotEntity toEntity(ArtistMetricsSnapshot s) {
        return ArtistMetricsSnapshotEntity.builder()
                .id(s.id())
                .artistId(s.artistId().value())
                .snapshotDate(s.snapshotDate())
                .spotifyPopularity(s.spotifyPopularity())
                .spotifyFollowers(s.spotifyFollowers())
                .lastReleaseDate(s.lastReleaseDate())
                .totalReleases(s.totalReleases())
                .createdAt(s.createdAt())
                .build();
    }
}
