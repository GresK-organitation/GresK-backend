package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.demand.CityDemandThresholdId;
import com.gresk.modules.discovery.infrastructure.persistence.entity.CityDemandThresholdEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;
import org.springframework.stereotype.Component;

@Component
public class CityDemandThresholdEntityMapper {

    public CityDemandThreshold toDomain(CityDemandThresholdEntity e) {
        return CityDemandThreshold.reconstitute(
                CityDemandThresholdId.of(e.getId()),
                ArtistId.of(e.getArtistId()),
                new CitySlug(e.getCitySlug()),
                e.getThreshold(),
                e.getActiveCountAtCrossing(),
                e.getReachedAt()
        );
    }

    public CityDemandThresholdEntity toEntity(CityDemandThreshold t) {
        return CityDemandThresholdEntity.builder()
                .id(t.getId().value())
                .artistId(t.getArtistId().value())
                .citySlug(t.getCitySlug().value())
                .threshold(t.getThreshold())
                .activeCountAtCrossing(t.getActiveCountAtCrossing())
                .reachedAt(t.getReachedAt())
                .build();
    }
}
