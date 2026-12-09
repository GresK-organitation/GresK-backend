package com.gresk.modules.discovery.infrastructure.persistence;

import com.gresk.modules.artist.infrastructure.persistence.ArtistEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Desglose de notas de reseña de un artista desde `reviews`. Vive en
 * `discovery` por el mismo motivo que CommunitySignalsQueryRepository.
 */
public interface ArtistRatingBreakdownQueryRepository extends Repository<ArtistEntity, UUID> {

    @Query(value = """
        SELECT
          COUNT(*)                                            AS reviewCount,
          CAST(AVG(r.artist_rating)   AS double precision)    AS avgArtist,
          CAST(AVG(r.sound_rating)    AS double precision)    AS avgSound,
          CAST(AVG(r.ambience_rating) AS double precision)    AS avgAmbience,
          CAST(AVG(r.venue_rating)    AS double precision)    AS avgVenue,
          CAST(AVG(r.setlist_rating)  AS double precision)    AS avgSetlist,
          CAST(AVG(r.overall_rating)  AS double precision)    AS avgOverall
        FROM reviews r
        JOIN event_artists ea ON ea.event_id = r.event_id
        WHERE ea.artist_id = :artistId AND r.status = 'PUBLISHED'
        """, nativeQuery = true)
    ArtistRatingBreakdownRow findBreakdown(@Param("artistId") UUID artistId);

    @Query(value = """
        SELECT
          CAST(r.event_id AS text)                          AS eventId,
          CAST(AVG(r.overall_rating) AS double precision)   AS avgOverall,
          COUNT(*)                                          AS reviewCount
        FROM reviews r
        WHERE r.event_id IN (:eventIds) AND r.status = 'PUBLISHED'
        GROUP BY r.event_id
        """, nativeQuery = true)
    List<EventRatingRow> findEventRatings(@Param("eventIds") Collection<UUID> eventIds);
}
