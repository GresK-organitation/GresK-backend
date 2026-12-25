package com.gresk.modules.discovery.infrastructure.web.dto;

import java.util.List;
import java.util.UUID;

public record DemandHeatmapResponse(UUID artistId, long totalActive, int windowDays, List<CellResponse> cells,
                                    long unresolvedCityCount, List<String> topUnresolvedSlugs) {

    /** @param intensity de 0 a 1 respecto a la ciudad más votada */
    public record CellResponse(String citySlug, String displayName, String countryCode, Double latitude, Double longitude,
                               long activeCount, long recentCount, double intensity, Integer nextThreshold,
                               Integer votesToNextThreshold) {}
}
