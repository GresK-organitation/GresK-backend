package com.gresk.modules.trends.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * @param reviewedAt    {@code null} si nadie lo ha revisado
 * @param lastFetchedAt la última vez que se leyó bien; {@code null} si aún no se ha leído
 */
public record FeedSourceResponse(UUID id, String name, String feedUrl, String sourceUrl, String status, Instant requestedAt,
                                 Instant reviewedAt, Instant lastFetchedAt) {}
