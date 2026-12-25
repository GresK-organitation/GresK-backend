package com.gresk.modules.event.application.command;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * @param startsHoursBefore horas antes del evento en que empieza; {@code null} = ya, o al abrir la venta
 * @param durationHours     cuánto dura; {@code null} = hasta que se quite
 */
public record SetDiscountCommand(UUID eventId, UUID promoterId, BigDecimal price, Integer startsHoursBefore, Integer durationHours) {}
