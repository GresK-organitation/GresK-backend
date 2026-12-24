package com.gresk.modules.trends.infrastructure.web.dto;

import java.util.UUID;

/** @param avgRating de 1 a 5 */
public record TopRatedArtistResponse(UUID artistId, String artistName, double avgRating, long reviewCount) {}
