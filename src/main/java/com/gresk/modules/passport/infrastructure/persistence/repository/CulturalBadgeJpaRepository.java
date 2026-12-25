package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.CulturalBadgeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CulturalBadgeJpaRepository extends JpaRepository<CulturalBadgeEntity, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO cultural_badges (id, user_id, badge_type, earned_at, criteria_snapshot) VALUES (:id, :user, :type, :now, :criteria)
            ON CONFLICT (user_id, badge_type) DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("id") UUID id, @Param("user") UUID userId, @Param("type") String type, @Param("now") Instant now,
                         @Param("criteria") String criteria);

    List<CulturalBadgeEntity> findByUserIdOrderByEarnedAtDesc(UUID userId);
}
