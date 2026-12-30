package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.discovery.domain.model.demand.DemandCity;
import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.model.demand.DemandSignalId;
import com.gresk.modules.discovery.domain.model.demand.DemandSignalStatus;
import com.gresk.modules.discovery.domain.model.demand.DemandSource;
import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DemandSignalEntityMapper {

    public DemandSignal toDomain(DemandSignalEntity e) {
        Coordinates coordinates = e.getLatitude() == null || e.getLongitude() == null ? null : Coordinates.of(e.getLatitude(), e.getLongitude());
        DemandCity city = new DemandCity(e.getCity(), new CitySlug(e.getCitySlug()), e.getGeoCityId(), e.getCountryCode(), coordinates);
        return DemandSignal.reconstitute(new DemandSignalId(e.getId()), ArtistId.of(e.getArtistId()), UserId.of(e.getUserId()), city,
                DemandSource.valueOf(e.getSource()), DemandSignalStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getFirstRaisedAt(),
                e.getRaisedAt(), e.getWithdrawnAt(), e.getReactivationCount());
    }

    public DemandSignalEntity toEntity(DemandSignal signal) {
        DemandCity city = signal.getCity();
        return DemandSignalEntity.builder()
                .id(signal.getId().value())
                .artistId(signal.getArtistId().value())
                .userId(signal.getUserId().value())
                .city(city.name())
                .citySlug(city.slug().value())
                .geoCityId(city.geoCityId())
                .countryCode(city.countryCode())
                .latitude(city.coordinates() == null ? null : city.coordinates().latitude())
                .longitude(city.coordinates() == null ? null : city.coordinates().longitude())
                .source(signal.getSource().name())
                .status(signal.getStatus().name())
                .withdrawnAt(signal.getWithdrawnAt())
                .reactivationCount(signal.getReactivationCount())
                .firstRaisedAt(signal.getFirstRaisedAt())
                .raisedAt(signal.getRaisedAt())
                .createdAt(signal.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
    }
}
