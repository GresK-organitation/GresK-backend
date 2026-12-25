package com.gresk.modules.rider.infrastructure.persistence.repository;

import com.gresk.modules.rider.infrastructure.persistence.entity.ChecklistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistJpaRepository extends JpaRepository<ChecklistEntity, UUID> {

    Optional<ChecklistEntity> findByEventId(UUID eventId);

    List<ChecklistEntity> findByEventIdIn(Collection<UUID> eventIds);
}
