package com.gresk.modules.discovery.infrastructure.persistence.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

/**
 * Consulta geoespacial de eventos en vivo cerca de una ubicación, combinando `events`
 * (módulo `event`) con `artists` + `artist_discovery_profile` (módulo `discovery`). Vive en
 * `discovery` para evitar dependencias inversas — mismo criterio que
 * {@code DiscoveryArtistQueryRepository}. Distancia calculada con la fórmula de Haversine
 * (aceptable en precisión y coste para un radio de hasta 15km; no requiere PostGIS).
 * Pre-filtro por bounding box en grados antes de la fórmula exacta para poder usar un
 * índice sobre las columnas de snapshot de lat/long.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventGeoQueryRepository {

    private final JdbcClient jdbc;

    private static final String QUERY = """
        SELECT
          e.id::text                                                       AS eventId,
          e.title                                                          AS eventTitle,
          e.venue_name_snapshot                                            AS venueName,
          e.event_date                                                     AS eventDate,
          COALESCE(e.discounted_amount, e.amount)                          AS price,
          a.id::text                                                       AS artistId,
          a.name                                                           AS artistName,
          a.image_asset_id                                                 AS imageAssetId,
          COALESCE(dp.size_tier, 'NO_SPOTIFY')                             AS sizeTier,
          6371000 * acos(LEAST(1.0, GREATEST(-1.0,
              cos(radians(:lat)) * cos(radians(e.venue_latitude_snapshot))
                  * cos(radians(e.venue_longitude_snapshot) - radians(:lng))
              + sin(radians(:lat)) * sin(radians(e.venue_latitude_snapshot))
          )))                                                              AS distanceMeters
        FROM events e
        JOIN event_artists ea ON ea.event_id = e.id
        JOIN artists a ON a.id = ea.artist_id
        LEFT JOIN artist_discovery_profile dp ON dp.artist_id = a.id
        LEFT JOIN artist_explore_profile ep ON ep.artist_id = a.id
        WHERE e.status = 'PUBLISHED'
          AND COALESCE(ep.visible, true)
          AND e.venue_latitude_snapshot IS NOT NULL
          AND e.venue_longitude_snapshot IS NOT NULL
          AND e.event_date BETWEEN :dateFrom AND :dateTo
          AND e.venue_latitude_snapshot  BETWEEN :lat - :boundingBoxDegrees AND :lat + :boundingBoxDegrees
          AND e.venue_longitude_snapshot BETWEEN :lng - :boundingBoxDegrees AND :lng + :boundingBoxDegrees
          AND (:genresCsv = '' OR EXISTS (
                SELECT 1 FROM event_genres eg WHERE eg.event_id = e.id AND eg.genre = ANY(string_to_array(:genresCsv, ','))))
          AND (CAST(:maxPrice AS NUMERIC) IS NULL OR COALESCE(e.discounted_amount, e.amount) <= :maxPrice)
        """;

    public List<NearbyEventRow> findNearby(double lat, double lng, double radiusMeters, double boundingBoxDegrees,
                                           Instant dateFrom, Instant dateTo, String genresCsv, BigDecimal maxPrice) {
        return jdbc.sql("SELECT * FROM (" + QUERY + ") ranked WHERE distanceMeters <= :radiusMeters ORDER BY distanceMeters ASC")
                .param("lat", lat)
                .param("lng", lng)
                .param("radiusMeters", radiusMeters)
                .param("boundingBoxDegrees", boundingBoxDegrees)
                .param("dateFrom", Timestamp.from(dateFrom))
                .param("dateTo", Timestamp.from(dateTo))
                .param("genresCsv", genresCsv)
                .param("maxPrice", maxPrice)
                .query(NearbyEventRow.class).list();
    }
}
