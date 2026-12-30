package com.gresk.modules.trends.infrastructure.web.dto;

import java.util.UUID;

/** @param sellThroughPercent de 0 a 100 */
public record HighestSellThroughResponse(UUID eventId, String eventTitle, double sellThroughPercent) {}
