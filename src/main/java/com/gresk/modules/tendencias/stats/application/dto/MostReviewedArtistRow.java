package com.gresk.modules.tendencias.stats.application.dto;

import java.util.UUID;

public record MostReviewedArtistRow(UUID artistId, String artistName, Long reviewCount) {}
