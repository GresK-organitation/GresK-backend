package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.SizeTier;
import com.gresk.modules.discovery.domain.model.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.entity.UserArtistDiscoveryEntity;
import com.gresk.modules.discovery.infrastructure.persistence.repository.UserArtistDiscoveryJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaUserArtistDiscoveryRepositoryAdapter implements UserArtistDiscoveryRepository {

    private final UserArtistDiscoveryJpaRepository repo;

    @Override
    @Transactional
    public UserArtistDiscovery save(UserArtistDiscovery discovery) {
        return toDomain(repo.save(toEntity(discovery)));
    }

    @Override
    public Optional<UserArtistDiscovery> findByUserAndArtist(UserId userId, ArtistId artistId) {
        return repo.findByUserIdAndArtistId(userId.value(), artistId.value()).map(this::toDomain);
    }

    @Override
    public List<UserArtistDiscovery> findAllByUser(UserId userId) {
        return repo.findByUserIdOrderByDiscoveredAtDesc(userId.value()).stream().map(this::toDomain).toList();
    }

    @Override
    public long countCreatedByUserSince(UserId userId, Instant since) {
        return repo.countByUserIdAndDiscoveredAtAfter(userId.value(), since);
    }

    private UserArtistDiscoveryEntity toEntity(UserArtistDiscovery d) {
        return UserArtistDiscoveryEntity.builder()
                .id(d.getId())
                .userId(d.getUserId().value())
                .artistId(d.getArtistId().value())
                .sizeTierAtDiscovery(d.getSizeTierAtDiscovery().name())
                .discoveredAt(d.getDiscoveredAt())
                .sources(d.getSources().stream().map(Enum::name).collect(Collectors.toCollection(HashSet::new)))
                .build();
    }

    private UserArtistDiscovery toDomain(UserArtistDiscoveryEntity e) {
        return UserArtistDiscovery.reconstitute(e.getId(), UserId.of(e.getUserId()), ArtistId.of(e.getArtistId()),
                SizeTier.valueOf(e.getSizeTierAtDiscovery()), e.getDiscoveredAt(),
                e.getSources().stream().map(DiscoverySource::valueOf).collect(Collectors.toSet()));
    }
}
