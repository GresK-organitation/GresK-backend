package com.gresk.modules.ticket.infrastructure.persistence;

import com.gresk.modules.ticket.domain.model.TicketStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataTicketRepository extends JpaRepository<JpaTicketEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM JpaTicketEntity t WHERE t.id = :id")
    Optional<JpaTicketEntity> findByIdWithLock(@Param("id") UUID id);

    @Query("SELECT t.id FROM JpaTicketEntity t WHERE t.status = :status AND t.purchasedAt < :limit ORDER BY t.purchasedAt")
    List<UUID> findIdsByStatusBefore(@Param("status") TicketStatus status, @Param("limit") ZonedDateTime limit);

    List<JpaTicketEntity> findByUserId(UUID userId);

    List<JpaTicketEntity> findByUserIdAndStatusNot(UUID userId, TicketStatus status);

    List<JpaTicketEntity> findByEventIdAndStatusNot(UUID eventId, TicketStatus status);

    boolean existsByUserIdAndEventIdAndStatusNot(UUID userId, UUID eventId, TicketStatus status);
}
