package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.util.UUID;

/** Una ciudad del catálogo propio, con sus coordenadas. */
public record GeoCity(UUID id, CitySlug slug, String countryCode, Coordinates coordinates) {}
