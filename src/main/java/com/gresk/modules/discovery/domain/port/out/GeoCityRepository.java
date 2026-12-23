package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.demand.GeoCity;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.util.Optional;

/** El catálogo propio de ciudades. */
public interface GeoCityRepository {

    Optional<GeoCity> findBySlug(CitySlug slug);
}
