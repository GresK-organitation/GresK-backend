package com.gresk.modules.promoter.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Un concierto de la promotora con sus ventas.
 *
 * @param showId          la producción de la que sale; nulo si se creó suelto
 * @param discountedPrice nulo si ahora mismo no hay descuento
 * @param genres          separados por comas; nulo si no tiene
 */
public record PromoterEvent(UUID id, UUID showId, String title, Instant eventDate, String venue, String city, String status,
                            int totalCapacity, long ticketsSold, BigDecimal revenue, BigDecimal basePrice, BigDecimal discountedPrice,
                            String genres, String coverImageUrl, double averageRating, FlashDeal flashDeal) {

    /** El descuento que ha configurado la promotora; los datos sin configurar van a nulo. */
    public record FlashDeal(boolean enabled, boolean applied, BigDecimal price, Integer hoursThreshold, Integer discountPercent,
                            Integer durationHours, Instant endsAt) {}

    /** Lo que cuesta ahora mismo una entrada. */
    public BigDecimal price() {
        return discountedPrice != null ? discountedPrice : basePrice;
    }

    /** Porcentaje del aforo vendido; 0 si aún no tiene aforo. */
    public double conversionRate() {
        return totalCapacity > 0 ? ticketsSold * 100.0 / totalCapacity : 0;
    }
}
