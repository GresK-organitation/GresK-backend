package com.gresk.modules.event.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record EventResponse(
        String     id,
        String     title,
        String     description,
        String     promoterId,
        String     status,
        // géneros
        List<String> genres,
        // precio original y precio con descuento (null si no hay descuento)
        BigDecimal amount,
        BigDecimal discountedAmount,
        String     currency,
        // aforo
        Integer    totalCapacity,
        Integer    availableCapacity,
        // fechas (Instant — timezone-safe)
        Instant    eventDate,
        Instant    revealAt,
        Instant    createdAt,
        // ubicación (snapshot del recinto elegido en el catálogo global, congelado al crear/editar)
        String     venueId,
        String     street,
        String     city,
        String     country,
        String     venue,
        Double     latitude,
        Double     longitude,
        // imagen de portada
        String     coverImageUrl,
        // artistas (orden = orden de cartel, cabeza de cartel primero)
        List<ArtistSummaryResponse> artists,
        // flash deal (null si no está configurado)
        Boolean    flashDealEnabled,
        Integer    flashDealHoursThreshold,
        Integer    flashDealDiscountPercent,
        Boolean    flashDealApplied,
        BigDecimal flashDealPrice,
        Integer    flashDealDurationHours,
        Instant    flashDealEndsAt
) {
    public record ArtistSummaryResponse(String id, String name, String imageUrl) {}
}
