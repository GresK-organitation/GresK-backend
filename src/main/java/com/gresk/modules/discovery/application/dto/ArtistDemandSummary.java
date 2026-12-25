package com.gresk.modules.discovery.application.dto;

import com.gresk.shared.domain.id.ArtistId;

public record ArtistDemandSummary(ArtistId artistId, long totalActive) {}
