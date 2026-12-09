package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.CityDemandThresholdId;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.infrastructure.persistence.entity.CityDemandThresholdEntity;
import org.springframework.stereotype.Component;

@Component
public class CityDemandThresholdMapper {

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
