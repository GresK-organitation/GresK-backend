package com.gresk.modules.artist.infrastructure.persistence.repository.epk;

import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkAssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EpkAssetJpaRepository extends JpaRepository<EpkAssetEntity, UUID> {

    List<EpkAssetEntity> findByArtistIdOrderByCreatedAt(UUID artistId);
}
