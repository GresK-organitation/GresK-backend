package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessRedemptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EarlyAccessRedemptionJpaRepository extends JpaRepository<EarlyAccessRedemptionEntity, UUID> {
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
    long countByEventId(UUID eventId);
}
