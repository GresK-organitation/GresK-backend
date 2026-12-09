package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.DemandSignal;
import com.gresk.modules.discovery.domain.model.DemandSignalId;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.model.valueobject.DemandCity;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSignalStatus;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DemandSignalMapper {

    public DemandSignal toDomain(DemandSignalEntity e) {
        Coordinates coordinates = e.getLatitude() != null && e.getLongitude() != null
                ? Coordinates.of(e.getLatitude(), e.getLongitude())
                : null;
        DemandCity city = new DemandCity(e.getCity(), new CitySlug(e.getCitySlug()), e.getCountryCode(), coordinates);

        return DemandSignal.reconstitute(
                DemandSignalId.of(e.getId()),
                ArtistId.of(e.getArtistId()),
                UserId.of(e.getUserId()),
                city,
                DemandSource.valueOf(e.getSource()),
                DemandSignalStatus.valueOf(e.getStatus()),
                e.getCreatedAt(),
                e.getFirstRaisedAt(),
                e.getWithdrawnAt(),
                e.getReactivationCount()
        );
    }

    public DemandSignalEntity toEntity(DemandSignal s) {
        DemandCity city = s.getCity();
        Coordinates coordinates = city.approxCoordinates();

        return DemandSignalEntity.builder()
                .id(s.getId().value())
                .artistId(s.getArtistId().value())
                .userId(s.getUserId().value())
                .city(city.rawValue())
                .citySlug(city.slug().value())
                .countryCode(city.countryCode())
                .latitude(coordinates != null ? coordinates.latitude() : null)
                .longitude(coordinates != null ? coordinates.longitude() : null)
                .source(s.getSource().name())
                .status(s.getStatus().name())
                .withdrawnAt(s.getWithdrawnAt())
                .reactivationCount(s.getReactivationCount())
                .firstRaisedAt(s.getFirstRaisedAt())
                .createdAt(s.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
    }
}
