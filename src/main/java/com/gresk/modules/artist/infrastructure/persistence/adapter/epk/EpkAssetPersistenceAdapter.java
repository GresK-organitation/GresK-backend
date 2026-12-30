package com.gresk.modules.artist.infrastructure.persistence.adapter.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkAssetEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.epk.EpkAssetEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.epk.EpkAssetJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpkAssetPersistenceAdapter implements EpkAssetRepository {

    private final EpkAssetJpaRepository jpa;
    private final EpkAssetEntityMapper mapper;

    @Override
    @Transactional
    public EpkAsset save(EpkAsset asset) {
        EpkAssetEntity changed = mapper.toEntity(asset);
        EpkAssetEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EpkAsset> findById(EpkAssetId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<EpkAsset> findByArtistId(ArtistId artistId) {
        return jpa.findByArtistIdOrderByCreatedAt(artistId.value()).stream().map(mapper::toDomain).toList();
    }
}
