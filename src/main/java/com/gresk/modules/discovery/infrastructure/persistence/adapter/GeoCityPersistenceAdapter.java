package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.GeoCity;
import com.gresk.modules.discovery.domain.port.out.GeoCityRepository;
import com.gresk.modules.discovery.infrastructure.persistence.repository.GeoCityJpaRepository;
import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GeoCityPersistenceAdapter implements GeoCityRepository {

    private final GeoCityJpaRepository jpa;

    @Override
    public Optional<GeoCity> findBySlug(CitySlug slug) {
        return jpa.findBySlug(slug.value()).map(city -> new GeoCity(city.getId(), slug, city.getCountryCode(),
                Coordinates.of(city.getLatitude(), city.getLongitude())));
    }
}
