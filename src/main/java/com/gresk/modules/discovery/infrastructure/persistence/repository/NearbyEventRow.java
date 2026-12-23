package com.gresk.modules.discovery.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.Instant;

/** Proyección nativa de la consulta geoespacial `events` + `event_artists` + `artists`. */
public record NearbyEventRow(String eventId, String eventTitle, String venueName, Instant eventDate, BigDecimal price,
                             String artistId, String artistName, String imageAssetId, String sizeTier, Double distanceMeters) {}
