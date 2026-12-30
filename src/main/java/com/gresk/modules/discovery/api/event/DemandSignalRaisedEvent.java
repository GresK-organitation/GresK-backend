package com.gresk.modules.discovery.api.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Alguien ha pedido que un artista venga a su ciudad, por primera vez o después de haberlo retirado.
 *
 * @param countryCode {@code null}, igual que las coordenadas, si la ciudad no está en el catálogo
 */
public record DemandSignalRaisedEvent(UUID artistId, UUID userId, String citySlug, String cityName, String countryCode,
                                      Double latitude, Double longitude, long activeVotesInCity, long activeVotes,
                                      String source, Instant occurredAt) {}
