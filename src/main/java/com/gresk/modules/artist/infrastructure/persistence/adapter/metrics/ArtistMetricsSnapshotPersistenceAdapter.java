package com.gresk.modules.artist.infrastructure.persistence.adapter.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.SpotifyTrend;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.metrics.ArtistSnapshotEntityMapper;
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
@Transactional(readOnly = true)
public class ArtistMetricsSnapshotPersistenceAdapter implements ArtistMetricsSnapshotRepository {

    private static final String TRENDS = """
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
            LIMIT :limit""";

    private final ArtistMetricsSnapshotJpaRepository jpa;
    private final ArtistSnapshotEntityMapper mapper;
    private final JdbcClient jdbc;

    @Override
    @Transactional
    public void save(ArtistMetricsSnapshot snapshot) {
        jpa.save(mapper.toEntity(snapshot));
    }

    @Override
    public boolean existsFor(ArtistId artistId, LocalDate date) {
        return jpa.existsByArtistIdAndSnapshotDate(artistId.value(), date);
    }

    @Override
    public Optional<ArtistMetricsSnapshot> findLatestByArtistId(ArtistId artistId) {
        return jpa.findFirstByArtistIdOrderBySnapshotDateDesc(artistId.value()).map(mapper::toDomain);
    }

    @Override
    public List<SpotifyTrend> findTrends(Set<MusicGenre> genres, int limit) {
        return jdbc.sql(TRENDS)
                .param("genres", genres.stream().map(Enum::name).toList())
                .param("limit", limit)
                .query(ArtistMetricsSnapshotPersistenceAdapter::toTrend).list();
    }

    @Override
    @Transactional
    public int deleteOlderThan(LocalDate cutoff) {
        return jpa.deleteOlderThan(cutoff);
    }

    private static SpotifyTrend toTrend(ResultSet row, int rowNumber) throws SQLException {
        return new SpotifyTrend(ArtistId.of(row.getObject("id", UUID.class)), row.getString("spotify_artist_id"), row.getString("name"),
                row.getObject("last_release_date", LocalDate.class),
                row.getObject("spotify_popularity", Integer.class), row.getObject("previous_popularity", Integer.class));
    }
}
