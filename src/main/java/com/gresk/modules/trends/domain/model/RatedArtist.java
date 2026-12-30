package com.gresk.modules.trends.domain.model;

import java.util.UUID;

/** Un artista y la nota media de los conciertos en los que ha tocado. */
public record RatedArtist(UUID artistId, String artistName, double avgRating, long reviewCount) {}
