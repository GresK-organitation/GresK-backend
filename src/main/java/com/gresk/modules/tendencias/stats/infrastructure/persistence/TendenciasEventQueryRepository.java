package com.gresk.modules.tendencias.stats.infrastructure.persistence;

import com.gresk.modules.tendencias.stats.application.dto.HighestSellThroughRow;
import com.gresk.modules.tendencias.stats.application.dto.MostDiscussedEventRow;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TendenciasEventQueryRepository {

    private final JdbcClient jdbc;

    public List<MostDiscussedEventRow> findMostDiscussedEvents(Instant from, Instant to, int limit) {
        return jdbc.sql("""
        SELECT r.event_id AS eventId, e.title AS eventTitle, COUNT(r.id) AS reviewCount
        FROM reviews r
        JOIN events e ON e.id = r.event_id
        WHERE r.created_at BETWEEN :from AND :to
        GROUP BY r.event_id, e.title
        ORDER BY reviewCount DESC
        LIMIT :limit
        """)
                .param("from", Timestamp.from(from))
                .param("to", Timestamp.from(to))
                .param("limit", limit)
                .query(MostDiscussedEventRow.class).list();
    }

    public List<HighestSellThroughRow> findHighestSellThrough(Instant from, Instant to, int limit) {
        return jdbc.sql("""
        SELECT id AS eventId, title AS eventTitle,
               CASE WHEN total_capacity > 0
                    THEN CAST(total_capacity - available_capacity AS DECIMAL(12,4)) / total_capacity * 100
                    ELSE 0.0
               END AS sellThroughPercent
        FROM events
        WHERE status IN ('PUBLISHED', 'FINISHED')
          AND event_date BETWEEN :from AND :to
          AND total_capacity IS NOT NULL AND total_capacity > 0
        ORDER BY sellThroughPercent DESC
        LIMIT :limit
        """)
                .param("from", Timestamp.from(from))
                .param("to", Timestamp.from(to))
                .param("limit", limit)
                .query(HighestSellThroughRow.class).list();
    }
}
