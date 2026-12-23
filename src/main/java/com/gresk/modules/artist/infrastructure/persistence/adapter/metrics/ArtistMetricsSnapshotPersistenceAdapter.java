package com.gresk.modules.artist.infrastructure.persistence.adapter.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.SpotifyTrend;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.ArtistMetricsSnapshotEntity;
import com.gresk.modules.artist.infrastructure.persistence.repository.metrics.ArtistMetricsSnapshotJpaRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ArtistMetricsSnapshotPersistenceAdapter implements ArtistMetricsSnapshotRepository {

    private final ArtistMetricsSnapshotJpaRepository jpaRepository;
    private final JdbcClient jdbc;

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

    @Override
    public List<SpotifyTrend> findTrends(Set<MusicGenre> genres, int limit) {
        return jdbc.sql("""
                        SELECT a.id, a.spotify_artist_id, a.name, m.last_release_date, m.spotify_popularity, m.previous_popularity
                        FROM artists a
                        LEFT JOIN LATERAL (
                            SELECT s.last_release_date, s.spotify_popularity,
                                   LEAD(s.spotify_popularity) OVER (ORDER BY s.snapshot_date DESC) AS previous_popularity
                            FROM artist_metrics_snapshot s
                            WHERE s.artist_id = a.id
                            ORDER BY s.snapshot_date DESC
                            LIMIT 1
                        ) m ON TRUE
                        WHERE a.spotify_artist_id IS NOT NULL
                          AND EXISTS (SELECT 1 FROM artist_genres g WHERE g.artist_id = a.id AND g.genre IN (:genres))
                        ORDER BY a.created_at DESC, a.id
                        LIMIT :limit""")
                .param("genres", genres.stream().map(Enum::name).toList())
                .param("limit", limit)
                .query(ArtistMetricsSnapshotPersistenceAdapter::toTrend).list();
    }

    private static SpotifyTrend toTrend(ResultSet row, int rowNumber) throws SQLException {
        return new SpotifyTrend(ArtistId.of(row.getObject("id", UUID.class)), row.getString("spotify_artist_id"), row.getString("name"),
                row.getObject("last_release_date", LocalDate.class),
                row.getObject("spotify_popularity", Integer.class), row.getObject("previous_popularity", Integer.class));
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
