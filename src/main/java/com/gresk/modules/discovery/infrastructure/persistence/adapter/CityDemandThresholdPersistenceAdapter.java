package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.domain.port.out.CityDemandThresholdRepository;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.CityDemandThresholdEntityMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.CityDemandThresholdJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CityDemandThresholdPersistenceAdapter implements CityDemandThresholdRepository {

    private final CityDemandThresholdJpaRepository jpa;
    private final CityDemandThresholdEntityMapper mapper;

    @Override
    public boolean exists(ArtistId artistId, CitySlug citySlug, int threshold) {
        return jpa.existsByArtistIdAndCitySlugAndThreshold(artistId.value(), citySlug.value(), threshold);
    }

    @Override
    @Transactional
    public void save(CityDemandThreshold threshold) {
        jpa.save(mapper.toEntity(threshold));
    }
}
