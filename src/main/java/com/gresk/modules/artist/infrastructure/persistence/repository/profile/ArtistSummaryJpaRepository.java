package com.gresk.modules.artist.infrastructure.persistence.repository.profile;

import com.gresk.modules.artist.infrastructure.persistence.entity.profile.ArtistEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Consultas de solo lectura para el resumen por artista. Una consulta por métrica
 * para toda la cartera de la promotora (nunca una por artista). Las fechas salen como
 * milisegundos epoch para no depender de cómo mapee Hibernate timestamptz en proyecciones.
 */
public interface ArtistSummaryJpaRepository extends Repository<ArtistEntity, UUID> {

    /** Primer bolo futuro de cada artista: eventos no cancelados/terminados y bookings activos. */
    @Query(value = """
        SELECT DISTINCT ON (x.artist_id)
               x.artist_id                                       AS "artistId",
               x.kind                                            AS "kind",
               x.ref_id                                          AS "refId",
               x.title                                           AS "title",
               x.city                                            AS "city",
               CAST(EXTRACT(EPOCH FROM x.event_date) * 1000 AS BIGINT) AS "dateMs"
          FROM (
                SELECT ea.artist_id, 'EVENT' AS kind, CAST(e.id AS text) AS ref_id, e.title AS title,
                       e.venue_city_snapshot AS city, e.event_date
                  FROM event_artists ea
                  JOIN events  e ON e.id = ea.event_id
                  JOIN artists a ON a.id = ea.artist_id
                 WHERE a.promoter_id = :promoterId
                   AND e.event_date >= :now
                   AND e.status IN ('DRAFT', 'PUBLISHED', 'SOLD_OUT')
                UNION ALL
                SELECT b.artist_id, 'BOOKING', CAST(b.id AS text), b.venue_name, b.venue_city, b.event_date
                  FROM bookings b
                  JOIN artists a ON a.id = b.artist_id
                 WHERE a.promoter_id = :promoterId
                   AND b.event_date >= :now
                   AND b.status IN ('HOLD_1', 'HOLD_2', 'CONFIRMED')
               ) x
         ORDER BY x.artist_id, x.event_date ASC
        """, nativeQuery = true)
    List<NextGigRow> findNextGigs(@Param("promoterId") UUID promoterId, @Param("now") Instant now);

    /** Último bolo ya celebrado de cada artista. */
    @Query(value = """
        SELECT x.artist_id                                       AS "artistId",
               CAST(EXTRACT(EPOCH FROM MAX(x.event_date)) * 1000 AS BIGINT) AS "dateMs"
          FROM (
                SELECT ea.artist_id, e.event_date
                  FROM event_artists ea
                  JOIN events  e ON e.id = ea.event_id
                  JOIN artists a ON a.id = ea.artist_id
                 WHERE a.promoter_id = :promoterId
                   AND e.event_date < :now
                   AND e.status IN ('PUBLISHED', 'SOLD_OUT', 'FINISHED')
                UNION ALL
                SELECT b.artist_id, b.event_date
                  FROM bookings b
                  JOIN artists a ON a.id = b.artist_id
                 WHERE a.promoter_id = :promoterId
                   AND b.event_date < :now
                   AND b.status = 'CONFIRMED'
               ) x
         GROUP BY x.artist_id
        """, nativeQuery = true)
    List<LastGigRow> findLastGigs(@Param("promoterId") UUID promoterId, @Param("now") Instant now);

    /** Alertas de documentos por caducar sin leer, por artista. */
    @Query(value = """
        SELECT d.artist_id AS "artistId", COUNT(*) AS "total"
          FROM document_expiry_alert d
         WHERE d.promoter_id = :promoterId
           AND d.read = false
         GROUP BY d.artist_id
        """, nativeQuery = true)
    List<CountRow> countUnreadDocumentAlerts(@Param("promoterId") UUID promoterId);

    /** Contratos vinculados al artista que aún no están firmados (borrador o enviados). */
    @Query(value = """
        SELECT c.linked_artist_id AS "artistId", COUNT(*) AS "total"
          FROM contracts c
         WHERE c.promoter_id = :promoterId
           AND c.linked_artist_id IS NOT NULL
           AND c.status IN ('DRAFT', 'SENT')
         GROUP BY c.linked_artist_id
        """, nativeQuery = true)
    List<CountRow> countOpenContracts(@Param("promoterId") UUID promoterId);

    interface NextGigRow {
        UUID   getArtistId();
        String getKind();
        String getRefId();
        String getTitle();
        String getCity();
        Long   getDateMs();
    }

    interface LastGigRow {
        UUID getArtistId();
        Long getDateMs();
    }

    interface CountRow {
        UUID getArtistId();
        Long getTotal();
    }
}
