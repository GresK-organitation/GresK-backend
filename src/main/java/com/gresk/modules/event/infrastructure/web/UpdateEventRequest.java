package com.gresk.modules.event.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Todos los campos opcionales: {@code null} significa "no tocar", ver {@code UpdateEventCommand}. */
public record UpdateEventRequest(
        String     title,
        String     description,
        List<String> genres,

        @DecimalMin("0.01") BigDecimal price,
        String     currency,

        @Min(1) Integer totalCapacity,

        Instant    eventDate,

        String     venueId,

        List<String> artistIds
) {}
