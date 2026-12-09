package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.CityDemandThresholdEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CityDemandThresholdJpaRepository extends JpaRepository<CityDemandThresholdEntity, UUID> {
    boolean existsByArtistIdAndCitySlugAndThreshold(UUID artistId, String citySlug, int threshold);

    List<CityDemandThresholdEntity> findByArtistId(UUID artistId);
}
