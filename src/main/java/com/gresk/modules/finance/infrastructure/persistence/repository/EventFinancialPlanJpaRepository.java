package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.infrastructure.persistence.entity.EventFinancialPlanEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventFinancialPlanJpaRepository extends JpaRepository<EventFinancialPlanEntity, UUID> {

    @EntityGraph(attributePaths = "costLines")
    Optional<EventFinancialPlanEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    @EntityGraph(attributePaths = "costLines")
    Optional<EventFinancialPlanEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId);
}
