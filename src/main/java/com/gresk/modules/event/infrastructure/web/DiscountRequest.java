package com.gresk.modules.event.infrastructure.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Cuerpo de PUT /api/v1/events/{id}/discount.
 *
 * @param price              precio rebajado
 * @param startsHoursBefore  horas antes del evento en que empieza; null = ya (o al abrir la venta)
 * @param durationHours      cuánto dura; null = hasta que se quite
 */
public record DiscountRequest(
        @NotNull @Positive BigDecimal price,
        @Min(1)            Integer    startsHoursBefore,
        @Min(1)            Integer    durationHours
) {}
