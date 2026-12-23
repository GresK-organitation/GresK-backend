package com.gresk.modules.discovery.domain.model.demand;

/**
 * Los votos activos de un artista en una ciudad.
 *
 * @param countryCode {@code null}, igual que las coordenadas, si la ciudad no está en el catálogo
 * @param recentCount los que se dieron dentro de la ventana del mapa
 */
public record CityDemandTally(String citySlug, String displayName, String countryCode, Double latitude, Double longitude,
                              long activeCount, long recentCount) {}
