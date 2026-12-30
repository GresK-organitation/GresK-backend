package com.gresk.modules.artist.infrastructure.persistence.repository.explore;

import com.gresk.modules.artist.infrastructure.persistence.entity.explore.ArtistExploreProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArtistExploreProfileJpaRepository extends JpaRepository<ArtistExploreProfileEntity, UUID> {
}
