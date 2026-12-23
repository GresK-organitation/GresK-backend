package com.gresk.modules.artist.infrastructure.persistence.adapter.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.SpotifyArtistView;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lecturas sueltas para otros módulos: consultas directas, sin pasar por el agregado. */
@Repository
@RequiredArgsConstructor
public class ArtistCatalogQueryAdapter implements ArtistCatalogApi {

    private static final int MAX_ARTISTS = 200;

    private final JdbcClient jdbc;

    @Override
    public List<SpotifyArtistView> findOnSpotify(Set<MusicGenre> genres) {
        if (genres.isEmpty()) return List.of();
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
                .param("limit", MAX_ARTISTS)
                .query(ArtistCatalogQueryAdapter::toView).list();
    }

    private static SpotifyArtistView toView(ResultSet row, int rowNumber) throws SQLException {
        return new SpotifyArtistView(row.getObject("id", UUID.class), row.getString("spotify_artist_id"), row.getString("name"),
                row.getObject("last_release_date", LocalDate.class),
                row.getObject("spotify_popularity", Integer.class), row.getObject("previous_popularity", Integer.class));
    }
}
