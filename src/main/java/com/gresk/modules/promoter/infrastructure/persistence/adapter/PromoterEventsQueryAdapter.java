package com.gresk.modules.promoter.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.PromoterEvent;
import com.gresk.modules.promoter.domain.port.out.PromoterEventsPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Modelo de lectura que une los conciertos con sus ventas y su producción en una sola consulta. */
@Repository
@RequiredArgsConstructor
public class PromoterEventsQueryAdapter implements PromoterEventsPort {

    private static final String SQL = """
            SELECT e.*,
                   (SELECT s.id FROM shows s WHERE s.linked_marketplace_event_id = e.id LIMIT 1) AS show_id,
                   (SELECT STRING_AGG(genre, ', ' ORDER BY genre) FROM event_genres WHERE event_id = e.id) AS genres,
                   sales.tickets_sold, sales.revenue
            FROM events e
            CROSS JOIN LATERAL (
                SELECT COUNT(*) AS tickets_sold, COALESCE(SUM(COALESCE(t.price_paid, e.amount)), 0) AS revenue
                FROM tickets t WHERE t.event_id = e.id AND t.status IN ('PURCHASED', 'USED')
            ) sales
            WHERE e.promoter_id = :promoterId
            ORDER BY e.event_date DESC, e.id""";

    private final JdbcClient jdbc;
    private final ImageUrlResolverPort images;

    @Override
    public List<PromoterEvent> findAll(PromoterId promoterId) {
        return jdbc.sql(SQL).param("promoterId", promoterId.value()).query(this::toEvent).list();
    }

    private PromoterEvent toEvent(ResultSet row, int number) throws SQLException {
        BigDecimal amount = row.getBigDecimal("amount");
        return new PromoterEvent(row.getObject("id", UUID.class), row.getObject("show_id", UUID.class), row.getString("title"),
                instant(row, "event_date"), row.getString("venue_name_snapshot"), row.getString("venue_city_snapshot"),
                row.getString("status"), row.getInt("total_capacity"), row.getLong("tickets_sold"), row.getBigDecimal("revenue"),
                amount != null ? amount : BigDecimal.ZERO, row.getBigDecimal("discounted_amount"), row.getString("genres"),
                images.resolveOrDefault(AssetId.of(row.getString("cover_image_asset_id"))), row.getDouble("avg_overall_rating"),
                new PromoterEvent.FlashDeal(row.getBoolean("flash_deal_enabled"), row.getBoolean("flash_deal_applied"),
                        row.getBigDecimal("flash_deal_price"), row.getObject("flash_deal_hours_threshold", Integer.class),
                        row.getObject("flash_deal_discount_percent", Integer.class),
                        row.getObject("flash_deal_duration_hours", Integer.class), instant(row, "flash_deal_ends_at")));
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        Timestamp value = row.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
