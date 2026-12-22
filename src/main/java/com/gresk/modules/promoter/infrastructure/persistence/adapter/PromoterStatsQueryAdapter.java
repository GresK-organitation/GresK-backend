package com.gresk.modules.promoter.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.PromoterStats;
import com.gresk.modules.promoter.domain.port.out.PromoterStatsPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Modelo de lectura sobre las tablas de {@code event}, {@code ticket} y {@code review}: sumar entradas en Java obligaría a
 * traerlas todas.
 */
@Repository
@RequiredArgsConstructor
public class PromoterStatsQueryAdapter implements PromoterStatsPort {

    private static final String SQL = """
            WITH own AS (
                SELECT *, status IN ('PUBLISHED', 'FINISHED') AS counted FROM events WHERE promoter_id = :promoterId
            ), sold AS (
                SELECT COALESCE(SUM(COALESCE(t.price_paid, e.amount)), 0)  AS revenue,
                       COUNT(*) FILTER (WHERE t.status = 'PURCHASED')      AS attendees
                FROM tickets t JOIN own e ON e.id = t.event_id
                WHERE e.counted AND t.status IN ('PURCHASED', 'USED')
            )
            SELECT sold.revenue, sold.attendees,
                   (SELECT COALESCE(AVG(r.overall_rating), 0) FROM reviews r JOIN own e ON e.id = r.event_id) AS rating,
                   totals.*
            FROM sold, (
                SELECT COUNT(*) FILTER (WHERE counted)                                        AS total_events,
                       COUNT(*) FILTER (WHERE status = 'PUBLISHED' AND event_date > now())    AS active_events,
                       COUNT(*) FILTER (WHERE status = 'DRAFT')                               AS pending_events,
                       COALESCE(AVG(COALESCE(discounted_amount, amount)) FILTER (WHERE counted), 0) AS avg_price,
                       COALESCE(100.0 * SUM(total_capacity - available_capacity) FILTER (WHERE counted)
                                / NULLIF(SUM(total_capacity) FILTER (WHERE counted), 0), 0)   AS sell_through
                FROM own
            ) totals""";

    private final JdbcClient jdbc;

    @Override
    public PromoterStats statsOf(PromoterId promoterId) {
        return jdbc.sql(SQL).param("promoterId", promoterId.value())
                .query((row, number) -> new PromoterStats(row.getBigDecimal("revenue"), row.getLong("total_events"),
                        row.getDouble("rating"), row.getLong("attendees"), row.getDouble("sell_through"),
                        row.getLong("active_events"), row.getLong("pending_events"), row.getBigDecimal("avg_price")))
                .single();
    }
}
