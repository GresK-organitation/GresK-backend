package com.gresk.modules.ticket.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ventas de un evento agrupadas por día natural (zona Europe/Madrid), con los días sin
 * ventas incluidos como 0 entre la primera venta y hoy. {@code unitPrice} es el precio
 * original del evento; {@code revenue} y {@code prices} usan lo que se pagó por cada entrada.
 */
public record EventSalesTimelineResponse(
        String eventId,
        int capacity,
        int totalSold,
        BigDecimal unitPrice,
        String currency,
        String eventDate,
        List<DayPoint> days,
        BigDecimal revenue,
        List<PriceTier> prices
) {
    public record PriceTier(BigDecimal price, String firstSoldOn, int sold, BigDecimal revenue) {}

    public record DayPoint(String date, int sold, int cumulative) {}
}
