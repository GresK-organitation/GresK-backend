package com.gresk.modules.show.infrastructure.persistence.repository;

import com.gresk.modules.show.infrastructure.persistence.entity.ShowLogEntryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShowLogEntryJpaRepository extends JpaRepository<ShowLogEntryEntity, UUID> {

    Page<ShowLogEntryEntity> findByShowId(UUID showId, Pageable page);
}
