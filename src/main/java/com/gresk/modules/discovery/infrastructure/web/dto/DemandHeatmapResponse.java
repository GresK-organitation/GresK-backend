package com.gresk.modules.discovery.infrastructure.web.dto;

import java.util.List;

public record DemandHeatmapResponse(String artistId, long totalActive, int windowDays, List<CellResponse> cells,
                                     long unresolvedCityCount, List<String> topUnresolvedSlugs) {

    public record CellResponse(String citySlug, String displayName, String countryCode, Double latitude,
                                Double longitude, long activeCount, long recentCount, double intensity,
                                Integer nextThreshold, Integer votesToNextThreshold) {
    }
}
