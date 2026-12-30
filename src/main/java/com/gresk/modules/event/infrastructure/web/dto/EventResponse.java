package com.gresk.modules.event.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** La ficha de un evento. En un borrador puede faltar casi todo. */
public record EventResponse(
        String id,
        String title,
        String description,
        String promoterId,
        @Schema(example = "PUBLISHED") String status,
        List<String> genres,
        @Schema(description = "Precio original") BigDecimal amount,
        @Schema(description = "Precio al que se vende ahora, si hay una rebaja activa") BigDecimal discountedAmount,
        String currency,
        @Schema(description = "El IVA que lleva dentro el precio, en %", example = "10.00") BigDecimal ticketVatRate,
        Integer totalCapacity,
        Integer availableCapacity,
        Instant eventDate,
        Instant revealAt,
        Instant createdAt,
        String venueId,
        String street,
        String city,
        String country,
        @Schema(description = "Nombre de la sala") String venue,
        Double latitude,
        Double longitude,
        String coverImageUrl,
        @Schema(description = "En el orden del cartel") List<ArtistSummaryResponse> artists,
        @Schema(description = "Si hay una rebaja, activa o preparada") Boolean flashDealEnabled,
        Integer flashDealHoursThreshold,
        Integer flashDealDiscountPercent,
        Boolean flashDealApplied,
        BigDecimal flashDealPrice,
        Integer flashDealDurationHours,
        Instant flashDealEndsAt) {

    public record ArtistSummaryResponse(String id, String name, String imageUrl) {}
}
