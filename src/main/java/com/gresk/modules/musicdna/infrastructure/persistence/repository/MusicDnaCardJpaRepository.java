package com.gresk.modules.musicdna.infrastructure.persistence.repository;

import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MusicDnaCardJpaRepository extends JpaRepository<MusicDnaCardEntity, UUID> {
    Optional<MusicDnaCardEntity> findByShareToken(String shareToken);

    Optional<MusicDnaCardEntity> findFirstByUserIdOrderByCreatedAtDesc(UUID userId);
}
