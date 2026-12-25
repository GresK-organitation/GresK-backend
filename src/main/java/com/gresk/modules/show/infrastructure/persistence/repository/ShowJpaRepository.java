package com.gresk.modules.show.infrastructure.persistence.repository;

import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.infrastructure.persistence.entity.ShowEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowJpaRepository extends JpaRepository<ShowEntity, UUID> {

    Optional<ShowEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<ShowEntity> findFirstByLinkedMarketplaceEventIdAndPromoterIdOrderByCreatedAt(UUID eventId, UUID promoterId);

    Page<ShowEntity> findByPromoterId(UUID promoterId, Pageable page);

    Page<ShowEntity> findByPromoterIdAndStatus(UUID promoterId, ShowStatus status, Pageable page);

    @Query("SELECT s.id FROM ShowEntity s WHERE s.status = 'OPCION_HOLD' AND s.holdExpiresAt < :now")
    List<UUID> findIdsWithHoldExpired(@Param("now") Instant now);
}
