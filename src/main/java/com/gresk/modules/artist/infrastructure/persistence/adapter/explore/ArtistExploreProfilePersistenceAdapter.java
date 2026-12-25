package com.gresk.modules.artist.infrastructure.persistence.adapter.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.explore.ArtistExploreProfileEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.explore.ArtistExploreProfileEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.explore.ArtistExploreProfileJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistExploreProfilePersistenceAdapter implements ArtistExploreProfileRepository {

    private final ArtistExploreProfileJpaRepository jpa;
    private final ArtistExploreProfileEntityMapper mapper;

    @Override
    public Optional<ArtistExploreProfile> findByArtistId(ArtistId artistId) {
        return jpa.findById(artistId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void save(ArtistId artistId, ArtistExploreProfile profile) {
        ArtistExploreProfileEntity changed = mapper.toEntity(artistId, profile);
        jpa.findById(artistId.value()).ifPresentOrElse(saved -> saved.update(changed), () -> jpa.save(changed));
    }
}
