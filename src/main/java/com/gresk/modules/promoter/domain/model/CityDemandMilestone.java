package com.gresk.modules.promoter.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Un artista ha llegado a cierto número de votos en una ciudad.
 *
 * @param votes el hito: 25, 50, 100 o 250
 */
public record CityDemandMilestone(UUID artistId, String artistName, String citySlug, String cityDisplayName, int votes, Instant reachedAt) {}
