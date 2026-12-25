package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.infrastructure.persistence.entity.ArtistDiscoveryProfileEntity;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.ArtistDiscoveryProfileEntityMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.ArtistDiscoveryProfileJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistDiscoveryProfilePersistenceAdapter implements ArtistDiscoveryProfileRepository {

    private final ArtistDiscoveryProfileJpaRepository jpa;
    private final ArtistDiscoveryProfileEntityMapper mapper;

    @Override
    @Transactional
    public void save(ArtistDiscoveryProfile profile) {
        ArtistDiscoveryProfileEntity changed = mapper.toEntity(profile);
        jpa.findByArtistId(profile.artistId().value()).ifPresentOrElse(saved -> saved.update(changed), () -> jpa.save(changed));
    }

    @Override
    public Optional<ArtistDiscoveryProfile> findByArtistId(ArtistId artistId) {
        return jpa.findByArtistId(artistId.value()).map(mapper::toDomain);
    }

    @Override
    public List<ArtistDiscoveryProfile> findAllByArtistIds(Collection<ArtistId> artistIds) {
        return jpa.findByArtistIdIn(artistIds.stream().map(ArtistId::value).toList()).stream().map(mapper::toDomain).toList();
    }
}
