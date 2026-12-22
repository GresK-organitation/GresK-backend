package com.gresk.modules.tendencias.stats.infrastructure.persistence;

import com.gresk.modules.tendencias.stats.application.dto.MostReviewedArtistRow;
import com.gresk.modules.tendencias.stats.application.dto.TopRatedArtistRow;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

/**
 * Repositorio de solo lectura para las tendencias de artistas. Vive en
 * `tendencias` (no en `artist`/`review`) para evitar dependencias inversas,
 * mismo criterio que PromoterStatsQueryRepository.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TendenciasArtistQueryRepository {

    private final JdbcClient jdbc;

    /**
     * Una reseña de una noche con varios artistas en cartel cuenta para todos ellos -- la
     * reseña es de la noche, no de un solo acto (decisión deliberada de la migración a
     * event_artists multivaluado).
     */
    public List<MostReviewedArtistRow> findMostReviewedArtists(Instant from, Instant to, int limit) {
        return jdbc.sql("""
        SELECT ea.artist_id AS artistId, a.name AS artistName, COUNT(r.id) AS reviewCount
        FROM reviews r
        JOIN events e ON e.id = r.event_id
        JOIN event_artists ea ON ea.event_id = e.id
        JOIN artists a ON a.id = ea.artist_id
        WHERE r.created_at BETWEEN :from AND :to
          AND NOT EXISTS (SELECT 1 FROM artist_explore_profile ep WHERE ep.artist_id = a.id AND ep.visible = false)
        GROUP BY ea.artist_id, a.name
        ORDER BY reviewCount DESC
        LIMIT :limit
        """)
                .param("from", Timestamp.from(from))
                .param("to", Timestamp.from(to))
                .param("limit", limit)
                .query(MostReviewedArtistRow.class).list();
    }

    public List<TopRatedArtistRow> findTopRatedArtists(int minReviews, int limit) {
        return jdbc.sql("""
        SELECT ea.artist_id AS artistId, a.name AS artistName,
               AVG(r.overall_rating) AS avgRating, COUNT(r.id) AS reviewCount
        FROM reviews r
        JOIN events e ON e.id = r.event_id
        JOIN event_artists ea ON ea.event_id = e.id
        JOIN artists a ON a.id = ea.artist_id
        WHERE NOT EXISTS (SELECT 1 FROM artist_explore_profile ep WHERE ep.artist_id = a.id AND ep.visible = false)
        GROUP BY ea.artist_id, a.name
        HAVING COUNT(r.id) >= :minReviews
        ORDER BY avgRating DESC
        LIMIT :limit
        """)
                .param("minReviews", minReviews)
                .param("limit", limit)
                .query(TopRatedArtistRow.class).list();
    }
}
