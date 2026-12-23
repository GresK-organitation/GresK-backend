package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface DemandSignalJpaRepository extends JpaRepository<DemandSignalEntity, UUID> {

    Optional<DemandSignalEntity> findByArtistIdAndUserId(UUID artistId, UUID userId);

    long countByArtistIdAndStatus(UUID artistId, String status);

    long countByArtistIdAndStatusAndCreatedAtBetween(UUID artistId, String status, Instant from, Instant to);

    long countByArtistIdAndCitySlugAndStatus(UUID artistId, String citySlug, String status);

    long countByUserIdAndStatusAndUpdatedAtAfter(UUID userId, String status, Instant since);

    boolean existsByArtistIdAndUserIdAndStatus(UUID artistId, UUID userId, String status);
}
