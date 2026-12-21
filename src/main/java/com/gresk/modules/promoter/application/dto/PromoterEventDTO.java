package com.gresk.modules.promoter.application.dto;

import java.math.BigDecimal;

public record PromoterEventDTO(
        String     id,
        String     showId,
        String     title,
        String     eventDate,
        String     venue,
        String     city,
        String     status,
        int        totalCapacity,
        int        ticketsSold,
        BigDecimal revenue,
        BigDecimal price,
        String     genre,
        String     coverImageUrl,
        Double     conversionRate,
        double     avgRating,
        // precio original (price es el que se cobra ahora mismo)
        BigDecimal basePrice,
        // descuento configurado por la promotora
        boolean    flashDealEnabled,
        boolean    flashDealApplied,
        BigDecimal flashDealPrice,
        Integer    flashDealHoursThreshold,
        Integer    flashDealDiscountPercent,
        Integer    flashDealDurationHours,
        String     flashDealEndsAt
) {}
