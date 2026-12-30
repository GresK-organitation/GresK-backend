package com.gresk.modules.discovery.api.event;

import java.time.Instant;
import java.util.UUID;

/** Alguien ha retirado su voto para que un artista vaya a su ciudad. */
public record DemandSignalWithdrawnEvent(UUID artistId, UUID userId, String citySlug, long activeVotesInCity, Instant occurredAt) {}
