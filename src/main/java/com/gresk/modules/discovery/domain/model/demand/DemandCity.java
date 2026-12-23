package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.util.Objects;
import java.util.UUID;

/**
 * La ciudad para la que alguien pide a un artista. Conserva el texto que escribió esa persona aunque la ciudad esté en el catálogo.
 *
 * @param geoCityId   {@code null}, igual que el país y las coordenadas, si no está en el catálogo
 */
public record DemandCity(String name, CitySlug slug, UUID geoCityId, String countryCode, Coordinates coordinates) {

    public DemandCity {
        Objects.requireNonNull(name);
        Objects.requireNonNull(slug);
    }

    public static DemandCity uncatalogued(String name, CitySlug slug) {
        return new DemandCity(name, slug, null, null, null);
    }

    public static DemandCity of(String name, GeoCity city) {
        return new DemandCity(name, city.slug(), city.id(), city.countryCode(), city.coordinates());
    }
}
