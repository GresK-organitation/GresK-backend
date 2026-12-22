package com.gresk.modules.tendencias.stats.application.dto;

import java.util.UUID;

public record TopRatedArtistRow(UUID artistId, String artistName, Double avgRating, Long reviewCount) {}
