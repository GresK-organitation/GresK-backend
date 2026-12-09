package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.model.valueobject.GeoCity;

import java.util.Optional;

/** Resuelve texto libre de ciudad contra el catálogo geográfico propio ({@code geo_cities}). */
public interface CityResolverPort {
    Optional<GeoCity> resolve(String rawCity);
    Optional<GeoCity> findBySlug(CitySlug slug);
}
