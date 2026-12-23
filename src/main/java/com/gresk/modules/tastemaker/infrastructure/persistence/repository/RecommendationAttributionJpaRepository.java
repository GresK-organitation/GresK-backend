package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationAttributionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface RecommendationAttributionJpaRepository extends JpaRepository<RecommendationAttributionEntity, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO recommendation_attributions (id, recommendation_id, tastemaker_id, ticket_id, user_id, event_id, attributed_at)
            VALUES (:id, :recommendation, :tastemaker, :ticket, :user, :event, :now)
            ON CONFLICT (ticket_id) DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("id") UUID id, @Param("recommendation") UUID recommendationId, @Param("tastemaker") UUID tastemakerId,
                         @Param("ticket") UUID ticketId, @Param("user") UUID userId, @Param("event") UUID eventId, @Param("now") Instant now);
}
