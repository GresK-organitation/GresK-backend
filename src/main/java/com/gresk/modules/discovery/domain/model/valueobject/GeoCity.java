package com.gresk.modules.discovery.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.util.Objects;

/**
 * Ciudad resuelta contra el catálogo geográfico propio ({@code geo_cities}).
 * {@code coordinates} es null cuando la ciudad todavía no ha sido
 * geocodificada — el heatmap la trata entonces como "no plotable".
 */
public record GeoCity(CitySlug slug, String displayName, String countryCode, Coordinates coordinates) {

    public GeoCity {
        Objects.requireNonNull(slug, "GeoCity slug is required");
        Objects.requireNonNull(displayName, "GeoCity displayName is required");
        if (countryCode != null) {
            countryCode = countryCode.trim().toUpperCase();
            if (!countryCode.matches("^[A-Z]{2}$")) {
                throw new IllegalArgumentException("GeoCity countryCode must be exactly 2 uppercase letters: " + countryCode);
            }
        }
    }
}
