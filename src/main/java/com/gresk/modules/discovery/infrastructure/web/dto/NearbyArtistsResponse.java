package com.gresk.modules.discovery.infrastructure.web.dto;

import java.util.List;

/** @param filtersWereWidened no había nada en el radio pedido y se ha ampliado */
public record NearbyArtistsResponse(List<NearbyArtistResponse> results, boolean filtersWereWidened) {}
