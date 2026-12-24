package com.gresk.modules.trends.domain.model;

import java.util.UUID;

/** Un artista y cuántas reseñas tienen sus conciertos. */
public record ReviewedArtist(UUID artistId, String artistName, long reviewCount) {}
