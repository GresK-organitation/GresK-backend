package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.UserArtistDiscoveryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface UserArtistDiscoveryJpaRepository extends JpaRepository<UserArtistDiscoveryEntity, UUID> {

    Optional<UserArtistDiscoveryEntity> findByUserIdAndArtistId(UUID userId, UUID artistId);

    Page<UserArtistDiscoveryEntity> findByUserId(UUID userId, Pageable page);

    long countByUserIdAndDiscoveredAtAfter(UUID userId, Instant since);
}
