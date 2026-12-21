package com.gresk.modules.promoter.infrastructure.persitence;

import com.gresk.modules.event.infrastructure.persistence.EventEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Read-only repository in the Promoter module.
 * Uses a native SQL LEFT JOIN to fetch event data together with real ticket
 * sales metrics in a single query (avoids N+1).
 */
public interface PromoterEventQueryRepository extends Repository<EventEntity, UUID> {

    @Query(value = """
            SELECT e.id,
                   (SELECT s.id FROM shows s
                     WHERE s.linked_marketplace_event_id = e.id LIMIT 1) AS show_id,
                   e.title,
                   e.event_date,
                   e.venue_name_snapshot AS venue,
                   e.venue_city_snapshot AS city,
                   e.status::text          AS status,
                   e.total_capacity,
                   e.amount,
                   e.discounted_amount,
                   e.flash_deal_enabled,
                   e.flash_deal_applied,
                   e.flash_deal_price,
                   e.flash_deal_hours_threshold,
                   e.flash_deal_discount_percent,
                   e.flash_deal_duration_hours,
                   e.flash_deal_ends_at,
                   (SELECT STRING_AGG(genre::text, ', ' ORDER BY genre)
                      FROM event_genres WHERE event_id = e.id) AS genre,
                   e.cover_image_asset_id AS cover_image_url,
                   e.avg_overall_rating,
                   COUNT(t.id)             AS tickets_sold,
                   COALESCE(SUM(COALESCE(t.price_paid, e.amount)) FILTER (WHERE t.id IS NOT NULL), 0) AS revenue
            FROM   events e
            LEFT JOIN tickets t
                   ON t.event_id = e.id
                  AND t.status IN ('PURCHASED', 'USED')
            WHERE  e.promoter_id = :promoterId
            GROUP  BY e.id
            ORDER  BY e.event_date DESC
            """,
            nativeQuery = true)
    List<PromoterEventSummary> findAllWithMetricsByPromoterId(
            @Param("promoterId") UUID promoterId
    );
}
