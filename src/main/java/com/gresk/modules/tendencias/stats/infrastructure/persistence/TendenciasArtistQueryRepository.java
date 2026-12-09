package com.gresk.modules.tendencias.stats.infrastructure.persistence;

import com.gresk.modules.review.infrastructure.persistence.ReviewEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repositorio de solo lectura para las tendencias de artistas. Vive en
 * `tendencias` (no en `artist`/`review`) para evitar dependencias inversas,
 * mismo criterio que PromoterStatsQueryRepository.
 */
public interface TendenciasArtistQueryRepository extends Repository<ReviewEntity, UUID> {

    /**
     * Una reseña de una noche con varios artistas en cartel cuenta para todos ellos -- la
     * reseña es de la noche, no de un solo acto (decisión deliberada de la migración a
     * event_artists multivaluado).
     */
    @Query(value = """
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
        """, nativeQuery = true)
    List<MostReviewedArtistRow> findMostReviewedArtists(
            @Param("from") Instant from, @Param("to") Instant to, @Param("limit") int limit);

    @Query(value = """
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
        """, nativeQuery = true)
    List<TopRatedArtistRow> findTopRatedArtists(
            @Param("minReviews") int minReviews, @Param("limit") int limit);
}
