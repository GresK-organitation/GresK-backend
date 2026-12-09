package com.gresk.modules.discovery.infrastructure.web;

import java.util.List;

public record NearbyArtistsResponse(List<NearbyArtistResponse> results, boolean filtersWereWidened) {
}
