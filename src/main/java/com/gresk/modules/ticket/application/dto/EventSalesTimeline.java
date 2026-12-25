package com.gresk.modules.ticket.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EventSalesTimeline(
        UUID eventId,
        int capacity,
        int totalSold,
        BigDecimal unitPrice,
        String currency,
        Instant eventDate,
        List<Day> days,
        BigDecimal revenue,
        List<PriceTier> prices
) {
    /** Ventas hechas a un mismo precio, en orden de primera venta. */
    public record PriceTier(BigDecimal price, LocalDate firstSoldOn, int sold, BigDecimal revenue) {}

    public record Day(LocalDate date, int sold, int cumulative) {}
}
