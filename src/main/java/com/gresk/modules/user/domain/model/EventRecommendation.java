package com.gresk.modules.user.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Un concierto que le puede gustar a un fan.
 *
 * @param category sus géneros, o «General» si no tiene
 * @param price    el que se paga ahora mismo; {@code null} si no tiene
 */
public record EventRecommendation(UUID eventId, String title, String location, Instant date, String imageUrl, String category,
                                  BigDecimal price) {

    public EventRecommendation {
        if (category == null || category.isBlank()) category = "General";
    }
}
