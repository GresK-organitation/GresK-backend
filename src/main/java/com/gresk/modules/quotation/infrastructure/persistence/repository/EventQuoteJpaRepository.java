package com.gresk.modules.quotation.infrastructure.persistence.repository;

import com.gresk.modules.quotation.infrastructure.persistence.entity.EventQuoteEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventQuoteJpaRepository extends JpaRepository<EventQuoteEntity, UUID> {

    @EntityGraph(attributePaths = "lines")
    Optional<EventQuoteEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId);
}
