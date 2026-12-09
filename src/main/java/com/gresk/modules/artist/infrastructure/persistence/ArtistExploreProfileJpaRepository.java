package com.gresk.modules.artist.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArtistExploreProfileJpaRepository extends JpaRepository<ArtistExploreProfileEntity, UUID> {
}
