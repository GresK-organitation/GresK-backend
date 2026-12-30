package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.time.Instant;

/** Un artista ha llegado a cierto número de votos en una ciudad. Se apunta una sola vez y no cambia, aunque luego se retiren. */
public record CityDemandThreshold(ArtistId artistId, CitySlug citySlug, int threshold, long activeVotes, Instant reachedAt) {}
