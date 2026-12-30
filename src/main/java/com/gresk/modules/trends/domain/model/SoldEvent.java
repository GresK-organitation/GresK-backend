package com.gresk.modules.trends.domain.model;

import java.util.UUID;

/** Un concierto y qué parte de su aforo se ha vendido, de 0 a 100. */
public record SoldEvent(UUID eventId, String eventTitle, double sellThroughPercent) {}
