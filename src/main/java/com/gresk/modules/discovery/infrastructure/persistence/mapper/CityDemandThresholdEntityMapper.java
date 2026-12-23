package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.infrastructure.persistence.entity.CityDemandThresholdEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CityDemandThresholdEntityMapper {

    public CityDemandThresholdEntity toEntity(CityDemandThreshold threshold) {
        return CityDemandThresholdEntity.builder()
                .id(UUID.randomUUID())
                .artistId(threshold.artistId().value())
                .citySlug(threshold.citySlug().value())
                .threshold(threshold.threshold())
                .activeCountAtCrossing(threshold.activeVotes())
                .reachedAt(threshold.reachedAt())
                .build();
    }
}
