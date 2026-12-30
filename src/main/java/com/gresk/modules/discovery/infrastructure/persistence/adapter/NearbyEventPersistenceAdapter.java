package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.port.out.NearbyEventPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Conciertos cerca de un punto. La distancia se calcula con la fórmula del haversine, de sobra para 15 km sin instalar PostGIS; antes se
 * descartan los que quedan fuera de un cuadrado, que sí puede usar un índice.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NearbyEventPersistenceAdapter implements NearbyEventPort {

    /** Algo más de lo que mide un metro, para que el cuadrado no deje fuera ningún resultado válido. */
    private static final double DEGREES_PER_METER = 1.0 / 100_000;

    private static final String SQL = """
            SELECT * FROM (
                SELECT e.id AS event_id, e.title AS event_title, e.venue_name_snapshot AS venue_name, e.event_date,
                       COALESCE(e.discounted_amount, e.amount) AS price, a.id AS artist_id, a.name AS artist_name, a.image_asset_id,
                       COALESCE(dp.size_tier, 'NO_SPOTIFY') AS size_tier, NULLIF(TRIM(a.spotify_artist_id), '') AS spotify_artist_id,
                       6371000 * acos(LEAST(1.0, GREATEST(-1.0,
                           cos(radians(:lat)) * cos(radians(e.venue_latitude_snapshot))
                               * cos(radians(e.venue_longitude_snapshot) - radians(:lng))
                           + sin(radians(:lat)) * sin(radians(e.venue_latitude_snapshot))))) AS distance
                FROM events e
                JOIN event_artists ea ON ea.event_id = e.id
                JOIN artists a ON a.id = ea.artist_id
                LEFT JOIN artist_discovery_profile dp ON dp.artist_id = a.id
                LEFT JOIN artist_explore_profile ep ON ep.artist_id = a.id
                WHERE e.status = 'PUBLISHED'
                  AND COALESCE(ep.visible, true)
                  AND e.event_date BETWEEN :from AND :to
                  AND e.venue_latitude_snapshot BETWEEN :lat - :latMargin AND :lat + :latMargin
                  AND e.venue_longitude_snapshot BETWEEN :lng - :lngMargin AND :lng + :lngMargin
                  AND (:genres = '' OR EXISTS (SELECT 1 FROM event_genres eg
                                               WHERE eg.event_id = e.id AND eg.genre = ANY(string_to_array(:genres, ','))))
                  AND (CAST(:maxPrice AS NUMERIC) IS NULL OR COALESCE(e.discounted_amount, e.amount) <= :maxPrice)
            ) nearby
            WHERE distance <= :radius
            ORDER BY distance, event_date, event_id, artist_id
            LIMIT 100""";

    private final JdbcClient jdbc;

    @Override
    public List<NearbyEvent> findNearby(NearbyFilters filters) {
        int radius = filters.radius().meters();
        double latMargin = radius * DEGREES_PER_METER;
        // Un grado de longitud mide menos cuanto más lejos del ecuador. En los polos se busca en todas.
        double lngMargin = Math.min(180, latMargin / Math.max(Math.cos(Math.toRadians(filters.location().latitude())), 1e-6));
        return jdbc.sql(SQL)
                .param("lat", filters.location().latitude())
                .param("lng", filters.location().longitude())
                .param("radius", radius)
                .param("latMargin", latMargin)
                .param("lngMargin", lngMargin)
                .param("from", Timestamp.from(filters.from()))
                .param("to", Timestamp.from(filters.to()))
                .param("genres", filters.genres().stream().map(Enum::name).collect(Collectors.joining(",")))
                .param("maxPrice", filters.maxPriceEur())
                .query((row, n) -> toEvent(row)).list();
    }

    private static NearbyEvent toEvent(ResultSet row) throws SQLException {
        return new NearbyEvent(row.getObject("event_id", UUID.class), row.getString("event_title"), row.getString("venue_name"),
                row.getTimestamp("event_date").toInstant(), row.getBigDecimal("price"), ArtistId.of(row.getObject("artist_id", UUID.class)),
                row.getString("artist_name"), row.getString("image_asset_id"), SizeTier.valueOf(row.getString("size_tier")),
                row.getString("spotify_artist_id"), (int) Math.round(row.getDouble("distance")));
    }
}
