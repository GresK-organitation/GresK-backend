package com.gresk.modules.trends.infrastructure.web.dto;

import java.util.UUID;

public record MostDiscussedEventResponse(UUID eventId, String eventTitle, long reviewCount) {}
