package com.gresk.modules.trends.infrastructure.web.dto;

import java.util.UUID;

public record MostReviewedArtistResponse(UUID artistId, String artistName, long reviewCount) {}
