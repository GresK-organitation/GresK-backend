package com.gresk.modules.tendencias.stats.application.dto;

import java.util.UUID;

public record HighestSellThroughRow(UUID eventId, String eventTitle, Double sellThroughPercent) {}
