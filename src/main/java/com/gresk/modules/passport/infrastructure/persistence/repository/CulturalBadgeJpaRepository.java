package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.CulturalBadgeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CulturalBadgeJpaRepository extends JpaRepository<CulturalBadgeEntity, UUID> {
    boolean existsByUserIdAndBadgeType(UUID userId, String badgeType);
    List<CulturalBadgeEntity> findByUserIdOrderByEarnedAtDesc(UUID userId);
}
