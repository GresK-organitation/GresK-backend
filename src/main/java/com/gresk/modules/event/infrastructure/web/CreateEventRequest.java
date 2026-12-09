package com.gresk.modules.event.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateEventRequest(
        @NotBlank String  title,
        String            description,
        @NotEmpty List<String> genres,

        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotBlank String  currency,

        @NotNull @Min(1) Integer totalCapacity,

        @NotNull Instant eventDate,
        Instant          revealAt,

        @NotBlank String  venueId,

        List<String>      artistIds,

        // Flash Deal (opcional — omitir o enviar null para no activarlo)
        Boolean           flashDealEnabled,
        @Min(1)           Integer flashDealHoursThreshold,
        @Min(1) @Max(99)  Integer flashDealDiscountPercent
) {}
