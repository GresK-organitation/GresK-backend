package com.gresk.modules.trends.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * @param link                dónde se lee
 * @param sourceUrl           la portada del medio; {@code null} si no se indicó
 * @param originalPublishedAt según su medio
 */
public record ChronicleResponse(UUID id, String title, String excerpt, String link, String sourceName, String sourceUrl,
                                Instant originalPublishedAt, Instant ingestedAt) {}
