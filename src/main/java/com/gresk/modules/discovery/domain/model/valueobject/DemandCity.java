package com.gresk.modules.discovery.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.util.Objects;

/**
 * Ciudad asociada a una señal de demanda concreta. Conserva siempre el
 * texto original tal como lo escribió el usuario ({@code rawValue}) —
 * aunque haya resuelto contra el catálogo geográfico — para no perder lo
 * que realmente vio/escribió, incluso si el catálogo cambia de nombre.
 */
public record DemandCity(String rawValue, CitySlug slug, String countryCode, Coordinates approxCoordinates) {

    public DemandCity {
        Objects.requireNonNull(rawValue, "DemandCity rawValue is required");
        Objects.requireNonNull(slug, "DemandCity slug is required");
    }

    /** Sin coincidencia en el catálogo geográfico: solo se conoce el slug derivado del texto libre. */
    public static DemandCity fromRaw(String raw) {
        return new DemandCity(raw, CitySlug.fromRaw(raw), null, null);
    }

    /** Construida a partir de una entrada resuelta del catálogo — slug/país/coordenadas vienen de allí. */
    public static DemandCity of(String raw, GeoCity geoCity) {
        Objects.requireNonNull(geoCity, "GeoCity is required to build a resolved DemandCity");
        return new DemandCity(raw, geoCity.slug(), geoCity.countryCode(), geoCity.coordinates());
    }

    public boolean isPlottable() {
        return approxCoordinates != null;
    }
}
