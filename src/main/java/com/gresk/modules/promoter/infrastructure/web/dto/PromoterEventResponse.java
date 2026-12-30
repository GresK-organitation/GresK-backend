package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.domain.model.PromoterEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @param price     el que se cobra ahora mismo
 * @param basePrice el original, sin descuento
 */
public record PromoterEventResponse(
        UUID id, UUID showId, String title, Instant eventDate, String venue, String city, String status, int totalCapacity,
        long ticketsSold, BigDecimal revenue, BigDecimal price, String genre, String coverImageUrl, double conversionRate,
        double avgRating, BigDecimal basePrice, boolean flashDealEnabled, boolean flashDealApplied, BigDecimal flashDealPrice,
        Integer flashDealHoursThreshold, Integer flashDealDiscountPercent, Integer flashDealDurationHours, Instant flashDealEndsAt) {

    public static PromoterEventResponse from(PromoterEvent event) {
        PromoterEvent.FlashDeal deal = event.flashDeal();
        return new PromoterEventResponse(event.id(), event.showId(), event.title(), event.eventDate(), event.venue(), event.city(),
                event.status(), event.totalCapacity(), event.ticketsSold(), event.revenue(), event.price(), event.genres(),
                event.coverImageUrl(), event.conversionRate(), event.averageRating(), event.basePrice(), deal.enabled(),
                deal.applied(), deal.price(), deal.hoursThreshold(), deal.discountPercent(), deal.durationHours(), deal.endsAt());
    }
}
