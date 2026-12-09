package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.domain.model.ProcessingStatus;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailMessageJpaRepository extends JpaRepository<EmailMessageEntity, UUID> {

    Optional<EmailMessageEntity> findByExternalMessageId(String externalMessageId);

    List<EmailMessageEntity> findByPromoterIdOrderByReceivedAtDesc(UUID promoterId);

    List<EmailMessageEntity> findByEventIdAndPromoterIdOrderByReceivedAtDesc(UUID eventId, UUID promoterId);

    List<EmailMessageEntity> findByEventIdAndPromoterIdOrderByReceivedAtDesc(
            UUID eventId, UUID promoterId, org.springframework.data.domain.Pageable pageable);

    /** Mensajes del hilo ya vinculados a una producción o a una ficha pública, el más reciente primero. */
    @org.springframework.data.jpa.repository.Query("""
            select e from EmailMessageEntity e
             where e.promoterId = :promoterId and e.externalThreadId = :threadId
               and (e.showId is not null or e.eventId is not null)
             order by e.receivedAt desc
            """)
    List<EmailMessageEntity> findLinkedInThread(
            @org.springframework.data.repository.query.Param("promoterId") UUID promoterId,
            @org.springframework.data.repository.query.Param("threadId") String externalThreadId,
            org.springframework.data.domain.Pageable pageable);

    List<EmailMessageEntity> findByPromoterIdAndExternalThreadIdOrderByReceivedAtAsc(UUID promoterId, String externalThreadId);

    boolean existsByExternalMessageId(String externalMessageId);

    List<EmailMessageEntity> findByProcessingStatusAndProcessingAttemptsLessThan(
            ProcessingStatus status, int maxAttempts);

    List<EmailMessageEntity> findByProcessingStatusAndProcessingAttemptsGreaterThanEqual(
            ProcessingStatus status, int maxAttempts);
}
