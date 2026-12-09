package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.model.valueobject.GeoCity;
import com.gresk.modules.discovery.domain.port.out.CityResolverPort;
import com.gresk.modules.discovery.infrastructure.persistence.entity.GeoCityEntity;
import com.gresk.modules.discovery.infrastructure.persistence.repository.GeoCityJpaRepository;
import com.gresk.shared.domain.valueobject.Coordinates;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resuelve texto libre de ciudad contra el catálogo geográfico propio
 * ({@code geo_cities}), cacheado en memoria — el catálogo es pequeño
 * (decenas/cientos de filas) y cambia con muy poca frecuencia.
 */
@Component
@RequiredArgsConstructor
public class CityCatalogResolverAdapter implements CityResolverPort {

    private final GeoCityJpaRepository geoCityJpaRepository;

    private final ConcurrentHashMap<String, GeoCity> citiesBySlug = new ConcurrentHashMap<>();

    @PostConstruct
    void init() {
        geoCityJpaRepository.findAll().forEach(entity -> citiesBySlug.put(entity.getSlug(), toDomain(entity)));
    }

    @Override
    public Optional<GeoCity> resolve(String rawCity) {
        if (rawCity == null || rawCity.isBlank()) {
            return Optional.empty();
        }
        CitySlug slug;
        try {
            slug = CitySlug.fromRaw(rawCity);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        return findBySlug(slug);
    }

    @Override
    public Optional<GeoCity> findBySlug(CitySlug slug) {
        GeoCity cached = citiesBySlug.get(slug.value());
        if (cached != null) {
            return Optional.of(cached);
        }
        return geoCityJpaRepository.findBySlug(slug.value()).map(entity -> {
            GeoCity geoCity = toDomain(entity);
            citiesBySlug.put(entity.getSlug(), geoCity);
            return geoCity;
        });
    }

    private GeoCity toDomain(GeoCityEntity entity) {
        Coordinates coordinates = entity.getLatitude() != null && entity.getLongitude() != null
                ? Coordinates.of(entity.getLatitude(), entity.getLongitude())
                : null;
        return new GeoCity(new CitySlug(entity.getSlug()), entity.getDisplayName(), entity.getCountryCode(),
                coordinates);
    }
}
