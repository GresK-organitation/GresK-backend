package com.gresk.modules.ticket.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EventSalesTimelineResponse(
        UUID eventId,
        int capacity,
        int totalSold,
        @Schema(description = "Precio original del evento") BigDecimal unitPrice,
        String currency,
        Instant eventDate,
        @Schema(description = "Un elemento por día en hora de Madrid, de la primera venta a hoy, también los días sin ventas") List<DayPoint> days,
        @Schema(description = "Suma de lo que se pagó por cada entrada") BigDecimal revenue,
        List<PriceTier> prices) {

    public record PriceTier(BigDecimal price, LocalDate firstSoldOn, int sold, BigDecimal revenue) {}

    public record DayPoint(LocalDate date, int sold, int cumulative) {}
}
