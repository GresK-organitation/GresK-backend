package com.gresk.modules.musicdna.infrastructure.persistence.repository;

import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardShareEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MusicDnaCardShareEventJpaRepository extends JpaRepository<MusicDnaCardShareEventEntity, UUID> {
}
