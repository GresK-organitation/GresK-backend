package com.gresk.modules.tendencias.stats.infrastructure.persistence;

import com.gresk.modules.tendencias.stats.application.dto.MostVisitedVenueRow;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

/**
 * "Sala más visitada": agrupa por el texto libre `events.venue` ya existente
 * (normalizado), sin necesitar un agregado Venue dedicado. Se retomará con
 * un módulo Venue completo cuando se aborde el mapa de calor por barrio.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TendenciasVenueQueryRepository {

    private final JdbcClient jdbc;

    public List<MostVisitedVenueRow> findMostVisitedVenues(Instant from, Instant to, int limit) {
        return jdbc.sql("""
        SELECT MIN(e.venue_name_snapshot) AS venueName,
               COUNT(DISTINCT t.id) AS attendeeCount,
               COUNT(DISTINCT e.id) AS eventCount
        FROM events e
        JOIN tickets t ON t.event_id = e.id AND t.status = 'PURCHASED'
        WHERE e.venue_name_snapshot IS NOT NULL AND TRIM(e.venue_name_snapshot) <> ''
          AND e.status IN ('PUBLISHED', 'FINISHED')
          AND e.event_date BETWEEN :from AND :to
        GROUP BY LOWER(TRIM(e.venue_name_snapshot))
        ORDER BY attendeeCount DESC
        LIMIT :limit
        """)
                .param("from", Timestamp.from(from))
                .param("to", Timestamp.from(to))
                .param("limit", limit)
                .query(MostVisitedVenueRow.class).list();
    }
}
