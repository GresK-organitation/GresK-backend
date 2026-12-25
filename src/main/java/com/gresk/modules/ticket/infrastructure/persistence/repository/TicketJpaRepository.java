package com.gresk.modules.ticket.infrastructure.persistence.repository;

import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.infrastructure.persistence.entity.TicketEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketJpaRepository extends JpaRepository<TicketEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TicketEntity t WHERE t.id = :id")
    Optional<TicketEntity> findByIdWithLock(@Param("id") UUID id);

    /** Siempre en el mismo orden: dos a la vez no se bloquean entre sí. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TicketEntity t WHERE t.eventId = :eventId AND t.status <> :status ORDER BY t.id")
    List<TicketEntity> findByEventIdAndStatusNotWithLock(@Param("eventId") UUID eventId, @Param("status") TicketStatus status);

    @Query("SELECT t.id FROM TicketEntity t WHERE t.status = :status AND t.purchasedAt < :limit ORDER BY t.purchasedAt")
    List<UUID> findIdsByStatusBefore(@Param("status") TicketStatus status, @Param("limit") Instant limit);

    Page<TicketEntity> findByUserId(UUID userId, Pageable pageable);

    List<TicketEntity> findByUserIdAndStatusIn(UUID userId, Collection<TicketStatus> statuses, Sort sort);

    List<TicketEntity> findByEventIdAndStatusIn(UUID eventId, Collection<TicketStatus> statuses);

    @Query("SELECT DISTINCT t.userId FROM TicketEntity t WHERE t.eventId = :eventId AND t.status = :status")
    List<UUID> findUserIds(@Param("eventId") UUID eventId, @Param("status") TicketStatus status);

    boolean existsByUserIdAndEventIdAndStatusNot(UUID userId, UUID eventId, TicketStatus status);

    @Query("""
            SELECT t.eventId AS eventId, COUNT(t) AS sold, COALESCE(SUM(t.pricePaid), 0) AS paid, COUNT(t) - COUNT(t.pricePaid) AS unpriced,
                   COUNT(t) FILTER (WHERE t.status = TicketStatus.USED) AS used
            FROM TicketEntity t WHERE t.eventId IN :eventIds AND t.status IN :statuses GROUP BY t.eventId""")
    List<SalesRow> sumSales(@Param("eventIds") Collection<UUID> eventIds, @Param("statuses") Collection<TicketStatus> statuses);

    interface SalesRow {
        UUID getEventId();
        long getSold();
        BigDecimal getPaid();
        long getUnpriced();
        long getUsed();
    }
}
