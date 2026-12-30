package com.gresk.modules.booking.application.query;

import com.gresk.modules.booking.domain.model.valueobject.DateRange;

import java.util.UUID;

/** @param venueId {@code null} para todas las salas */
public record VenueGanttQuery(UUID promoterId, DateRange range, UUID venueId) {}
