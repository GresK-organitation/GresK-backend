package com.gresk.modules.ticket.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ventas de un evento agrupadas por día natural (zona Europe/Madrid), con los días sin
 * ventas incluidos como 0 entre la primera venta y hoy. {@code unitPrice} es el precio
 * actual del evento: los tickets no guardan el precio pagado, así que la recaudación por
 * día es una aproximación si el precio o el descuento han cambiado.
 */
public record EventSalesTimelineResponse(
        String eventId,
        int capacity,
        int totalSold,
        BigDecimal unitPrice,
        String currency,
        String eventDate,
        List<DayPoint> days
) {
    public record DayPoint(String date, int sold, int cumulative) {}
}
