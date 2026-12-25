package com.gresk.modules.trends.domain.model;

import java.util.UUID;

/** Un concierto y cuántas reseñas tiene. */
public record DiscussedEvent(UUID eventId, String eventTitle, long reviewCount) {}
