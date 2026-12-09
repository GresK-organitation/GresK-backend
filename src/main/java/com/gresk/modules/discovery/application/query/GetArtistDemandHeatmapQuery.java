package com.gresk.modules.discovery.application.query;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;

public record GetArtistDemandHeatmapQuery(ArtistId artistId, Integer windowDays, Integer minVotesPerCell,
                                           Integer limit) {
}
