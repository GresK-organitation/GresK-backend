package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.discovery.domain.model.proximity.NearbyArtistResult;

import java.util.List;

/**
 * Resultado del radar de proximidad. {@code filtersWereWidened} indica que la búsqueda
 * original no tuvo resultados y se amplió el radio automáticamente (edge case: filtros
 * combinados demasiado estrictos en ciudades de baja densidad) — la UI debe comunicarlo
 * ("ampliamos a 5km porque no había nada a 1km") en vez de mostrar resultados sin explicación.
 */
public record NearbyArtistsResult(List<NearbyArtistResult> results, boolean filtersWereWidened) {
}
