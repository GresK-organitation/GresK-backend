package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailMessageEntity;
import com.gresk.shared.domain.LinkStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailMessageJpaRepository extends JpaRepository<EmailMessageEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM EmailMessageEntity m WHERE m.id = :id")
    Optional<EmailMessageEntity> findByIdForUpdate(@Param("id") UUID id);

    Optional<EmailMessageEntity> findByPromoterIdAndExternalMessageId(UUID promoterId, String externalMessageId);

    Page<EmailMessageEntity> findByPromoterId(UUID promoterId, Pageable page);

    Page<EmailMessageEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId, Pageable page);

    Page<EmailMessageEntity> findByPromoterIdAndExternalThreadId(UUID promoterId, String externalThreadId, Pageable page);

    @Query("""
            SELECT m FROM EmailMessageEntity m
            WHERE m.promoterId = :promoterId AND m.externalThreadId = :threadId AND m.linkStatus IN :statuses
              AND (m.linkStatus <> LinkStatus.LINKED OR m.showId IS NOT NULL OR m.eventId IS NOT NULL)
            """)
    List<EmailMessageEntity> findLinkedInThread(@Param("promoterId") UUID promoterId, @Param("threadId") String threadId,
                                                @Param("statuses") Collection<LinkStatus> statuses, Pageable page);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE EmailMessageEntity m
            SET m.linkStatus = :status, m.showId = :showId, m.eventId = :eventId, m.version = m.version + 1
            WHERE m.promoterId = :promoterId AND m.externalThreadId = :threadId AND m.id <> :source
              AND (m.linkStatus = LinkStatus.UNASSIGNED
                   OR (m.linkStatus = :previousStatus AND m.showId IS NOT DISTINCT FROM :previousShowId
                       AND m.eventId IS NOT DISTINCT FROM :previousEventId))
            """)
    void relinkThread(@Param("promoterId") UUID promoterId, @Param("threadId") String threadId, @Param("source") UUID source,
                      @Param("status") LinkStatus status, @Param("showId") UUID showId, @Param("eventId") UUID eventId,
                      @Param("previousStatus") LinkStatus previousStatus, @Param("previousShowId") UUID previousShowId,
                      @Param("previousEventId") UUID previousEventId);

    @Query("""
            SELECT m.classification AS classification, COUNT(m) AS total, MAX(m.receivedAt) AS lastReceivedAt FROM EmailMessageEntity m
            WHERE m.eventId = :eventId AND m.promoterId = :promoterId
            GROUP BY m.classification
            """)
    List<ClassificationCount> countByClassification(@Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId);

    @Query("""
            SELECT m.id FROM EmailMessageEntity m
            WHERE (m.processingStatus = ProcessingStatus.FAILED AND m.nextAttemptAt <= :now)
               OR (m.processingStatus = ProcessingStatus.PENDING AND m.createdAt < :stuckBefore)
               OR (m.processingStatus = ProcessingStatus.PROCESSING AND m.lastAttemptAt < :stuckBefore)
            ORDER BY m.receivedAt
            """)
    List<UUID> findToProcess(@Param("now") Instant now, @Param("stuckBefore") Instant stuckBefore, Pageable page);

    /** Correos de un evento de un tipo; {@code classification} es null si todavía no se han clasificado. */
    interface ClassificationCount {
        EmailClassification getClassification();
        long getTotal();
        Instant getLastReceivedAt();
    }
}
