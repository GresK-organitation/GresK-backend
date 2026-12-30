package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.ThreadNegotiationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ThreadNegotiationJpaRepository extends JpaRepository<ThreadNegotiationEntity, UUID> {

    Optional<ThreadNegotiationEntity> findByPromoterIdAndThreadId(UUID promoterId, String threadId);

    @Query("""
            SELECT n FROM ThreadNegotiationEntity n
            WHERE n.promoterId = :promoterId
              AND n.threadId IN (SELECT m.externalThreadId FROM EmailMessageEntity m WHERE m.showId = :showId AND m.promoterId = :promoterId)
            """)
    Page<ThreadNegotiationEntity> findByShow(@Param("showId") UUID showId, @Param("promoterId") UUID promoterId, Pageable page);
}
