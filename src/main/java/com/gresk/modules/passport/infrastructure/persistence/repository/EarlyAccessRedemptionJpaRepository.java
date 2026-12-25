package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessRedemptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface EarlyAccessRedemptionJpaRepository extends JpaRepository<EarlyAccessRedemptionEntity, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO early_access_redemptions (id, user_id, event_id, redeemed_at) VALUES (:id, :user, :event, :now)
            ON CONFLICT (user_id, event_id) DO NOTHING""", nativeQuery = true)
    int insertIfMissing(@Param("id") UUID id, @Param("user") UUID userId, @Param("event") UUID eventId, @Param("now") Instant now);

    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);

    long countByEventId(UUID eventId);
}
