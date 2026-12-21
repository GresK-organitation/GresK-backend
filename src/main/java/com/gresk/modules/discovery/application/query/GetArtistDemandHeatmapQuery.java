package com.gresk.modules.discovery.application.query;

import com.gresk.shared.domain.id.ArtistId;

public record GetArtistDemandHeatmapQuery(ArtistId artistId, Integer windowDays, Integer minVotesPerCell,
                                           Integer limit) {
}
