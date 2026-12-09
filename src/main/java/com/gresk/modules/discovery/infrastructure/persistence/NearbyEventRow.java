package com.gresk.modules.discovery.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;

/** Proyección nativa de la consulta geoespacial `events` + `event_artists` + `artists`. */
public interface NearbyEventRow {
    String getEventId();
    String getEventTitle();
    String getVenueName();
    Instant getEventDate();
    BigDecimal getPrice();
    String getArtistId();
    String getArtistName();
    String getImageAssetId();
    String getSizeTier();
    Double getDistanceMeters();
}
