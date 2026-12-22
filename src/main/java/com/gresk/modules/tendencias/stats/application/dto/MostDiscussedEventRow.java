package com.gresk.modules.tendencias.stats.application.dto;

import java.util.UUID;

public record MostDiscussedEventRow(UUID eventId, String eventTitle, Long reviewCount) {}
