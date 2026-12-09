package com.gresk.modules.setlist.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataSetlistRepository extends JpaRepository<SetlistEntity, UUID> {
    Optional<SetlistEntity> findByEventId(UUID eventId);
}
