package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.entity.UserArtistDiscoveryEntity;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.UserArtistDiscoveryEntityMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.UserArtistDiscoveryJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserArtistDiscoveryPersistenceAdapter implements UserArtistDiscoveryRepository {

    private final UserArtistDiscoveryJpaRepository jpa;
    private final UserArtistDiscoveryEntityMapper mapper;

    @Override
    @Transactional
    public void save(UserArtistDiscovery discovery) {
        UserArtistDiscoveryEntity changed = mapper.toEntity(discovery);
        jpa.findById(changed.getId()).ifPresentOrElse(saved -> saved.update(changed), () -> jpa.save(changed));
    }

    @Override
    public Optional<UserArtistDiscovery> find(UserId userId, ArtistId artistId) {
        return jpa.findByUserIdAndArtistId(userId.value(), artistId.value()).map(mapper::toDomain);
    }

    @Override
    public List<UserArtistDiscovery> findAllByUser(UserId userId) {
        return jpa.findByUserIdOrderByDiscoveredAtDesc(userId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countDiscoveredSince(UserId userId, Instant since) {
        return jpa.countByUserIdAndDiscoveredAtAfter(userId.value(), since);
    }
}
