package com.gresk.modules.discovery.domain.model.nearby;

import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Filtros del radar de proximidad. No sustituye a {@link DiscoveryFilters} (ese sigue
 * siendo el filtro de la lista/búsqueda general de Discovery, que filtra por ciudad como
 * texto libre) — este es específico del radar geoespacial: distancia real (lat/long + radio),
 * género, precio máximo y ventana de fecha. Deliberadamente independiente del número de
 * oyentes/tamaño del artista (ese filtro vive solo en {@link DiscoveryFilters}) para que el
 * radar recomiende únicamente por cercanía.
 */
public record ProximityDiscoveryFilters(
        Coordinates userLocation,
        SearchRadius radius,
        Set<MusicGenre> genres,
        Optional<BigDecimal> maxPriceEur,
        Instant dateFrom,
        Instant dateTo
) {
    public ProximityDiscoveryFilters {
        Objects.requireNonNull(userLocation, "userLocation is required");
        Objects.requireNonNull(radius, "radius is required");
        genres = genres == null ? Set.of() : Set.copyOf(genres);
        maxPriceEur = maxPriceEur == null ? Optional.empty() : maxPriceEur;
        Objects.requireNonNull(dateFrom, "dateFrom is required");
        Objects.requireNonNull(dateTo, "dateTo is required");
    }

    /** Degradación en cascada cuando el resultado es 0 (edge case: filtros combinados vacían la ciudad). */
    public ProximityDiscoveryFilters widenRadius() {
        return new ProximityDiscoveryFilters(userLocation, radius.widened(), genres, maxPriceEur, dateFrom, dateTo);
    }
}
