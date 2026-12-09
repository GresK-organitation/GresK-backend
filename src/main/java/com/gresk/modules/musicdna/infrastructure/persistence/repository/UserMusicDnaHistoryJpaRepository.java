package com.gresk.modules.musicdna.infrastructure.persistence.repository;

import com.gresk.modules.musicdna.infrastructure.persistence.entity.UserMusicDnaHistoryEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserMusicDnaHistoryJpaRepository extends JpaRepository<UserMusicDnaHistoryEntity, UUID> {
    List<UserMusicDnaHistoryEntity> findByUserIdOrderByCalculatedAtDesc(UUID userId, Pageable pageable);
}
