package com.gresk.modules.ticket.application.usecase;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record EventSalesTimeline(
        String eventId,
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
