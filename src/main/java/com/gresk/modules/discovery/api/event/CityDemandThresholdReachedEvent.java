package com.gresk.modules.discovery.api.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Un artista ha llegado a cierto número de votos en una ciudad. Se publica una sola vez por artista, ciudad y umbral.
 *
 * @param countryCode {@code null}, igual que las coordenadas, si la ciudad no está en el catálogo
 */
public record CityDemandThresholdReachedEvent(UUID artistId, String citySlug, String cityName, String countryCode,
                                              Double latitude, Double longitude, int threshold, long activeVotes,
                                              Instant occurredAt) {}
