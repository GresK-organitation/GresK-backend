package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.valueobject.CitySlug;

/**
 * Resultado crudo de agregar señales de demanda activas por ciudad para un
 * artista, antes de que la capa de aplicación calcule la intensidad y los
 * próximos umbrales de una celda del heatmap.
 */
public record CityDemandTally(CitySlug citySlug, String displayName, String countryCode, Double latitude,
                               Double longitude, long activeCount, long recentCount) {
}
