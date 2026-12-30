package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.infrastructure.persistence.entity.UserArtistDiscoveryEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserArtistDiscoveryEntityMapper {

    public UserArtistDiscovery toDomain(UserArtistDiscoveryEntity e) {
        return UserArtistDiscovery.reconstitute(e.getId(), UserId.of(e.getUserId()), ArtistId.of(e.getArtistId()),
                SizeTier.valueOf(e.getSizeTierAtDiscovery()), e.getDiscoveredAt(),
                e.getSources().stream().map(DiscoverySource::valueOf).collect(Collectors.toSet()));
    }

    public UserArtistDiscoveryEntity toEntity(UserArtistDiscovery discovery) {
        return UserArtistDiscoveryEntity.builder()
                .id(discovery.getId())
                .userId(discovery.getUserId().value())
                .artistId(discovery.getArtistId().value())
                .sizeTierAtDiscovery(discovery.getSizeTierAtDiscovery().name())
                .discoveredAt(discovery.getDiscoveredAt())
                .sources(discovery.getSources().stream().map(Enum::name).collect(Collectors.toSet()))
                .build();
    }
}
