package com.gresk.modules.discovery.application.dto;

public record DemandHeatCell(String citySlug, String displayName, String countryCode, Double latitude,
                              Double longitude, long activeCount, long recentCount, double intensity,
                              Integer nextThreshold, Integer votesToNextThreshold) {
}
