package com.gresk.modules.discovery.application.dto;

import java.util.List;

public record ArtistDemandHeatmap(String artistId, long totalActive, int windowDays, List<DemandHeatCell> cells,
                                   long unresolvedCityCount, List<String> topUnresolvedSlugs) {
}
