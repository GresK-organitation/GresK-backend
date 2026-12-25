package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailDraftReplyEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailDraftReplyJpaRepository extends JpaRepository<EmailDraftReplyEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM EmailDraftReplyEntity d WHERE d.id = :id")
    Optional<EmailDraftReplyEntity> findByIdForUpdate(@Param("id") UUID id);

    Page<EmailDraftReplyEntity> findByPromoterIdAndStatus(UUID promoterId, DraftReplyStatus status, Pageable page);

    @Query("""
            SELECT COUNT(d) FROM EmailDraftReplyEntity d JOIN EmailMessageEntity m ON m.id = d.emailId
            WHERE m.eventId = :eventId AND d.promoterId = :promoterId AND d.status = :status
            """)
    int countByEvent(@Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId, @Param("status") DraftReplyStatus status);

    @Query("SELECT d.id FROM EmailDraftReplyEntity d WHERE d.status = :status AND d.approvedAt < :limit")
    List<UUID> findIdsApprovedBefore(@Param("status") DraftReplyStatus status, @Param("limit") Instant limit);
}
