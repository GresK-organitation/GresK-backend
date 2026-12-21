package com.gresk.modules.event.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventJpaRepository
        extends JpaRepository<EventEntity, UUID>,
                JpaSpecificationExecutor<EventEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EventEntity e WHERE e.id = :id")
    Optional<EventEntity> findByIdWithLock(@Param("id") UUID id);

    /** Una sola sentencia: la condición y el descuento de plazas se evalúan con la fila bloqueada. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE events
            SET    available_capacity = available_capacity - :seats,
                   status     = CASE WHEN available_capacity = :seats THEN 'SOLD_OUT' ELSE status END,
                   version    = version + 1,
                   updated_at = NOW()
            WHERE  id = :id
              AND  status = 'PUBLISHED'
              AND  available_capacity >= :seats
            """, nativeQuery = true)
    int reserveSeats(@Param("id") UUID id, @Param("seats") int seats);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE events
            SET    available_capacity = LEAST(total_capacity, available_capacity + :seats),
                   status     = CASE WHEN status = 'SOLD_OUT' THEN 'PUBLISHED' ELSE status END,
                   version    = version + 1,
                   updated_at = NOW()
            WHERE  id = :id
            """, nativeQuery = true)
    int releaseSeats(@Param("id") UUID id, @Param("seats") int seats);

    /**
     * Eventos de última hora: publicados, con inicio en las próximas 48 horas y plazas disponibles.
     */
    @Query(value = """
            SELECT * FROM events
            WHERE  status             = 'PUBLISHED'
              AND  event_date         >= NOW()
              AND  event_date         < NOW() + INTERVAL '48 hours'
              AND  available_capacity > 0
            ORDER BY event_date ASC
            """, nativeQuery = true)
    List<EventEntity> findLastMinuteEvents();

    /**
     * Candidatos para el flash deal: eventos publicados con flash deal activo,
     * aún no aplicado, con entradas disponibles y dentro de su propia ventana temporal.
     * El umbral es por fila (flash_deal_hours_threshold; NULL = en cuanto se publique),
     * lo que requiere SQL nativo.
     */
    @Query(value = """
            SELECT * FROM events
            WHERE  status                    = 'PUBLISHED'
              AND  flash_deal_enabled        = true
              AND  flash_deal_applied        = false
              AND  available_capacity        > 0
              AND  event_date                > NOW()
              AND  (flash_deal_hours_threshold IS NULL
                    OR event_date <= NOW() + (flash_deal_hours_threshold * INTERVAL '1 hour'))
            ORDER BY event_date ASC
            """, nativeQuery = true)
    List<EventEntity> findEligibleForFlashDeal();

    /** Rebajas activas cuya duración ya se ha cumplido. */
    @Query(value = """
            SELECT * FROM events
            WHERE  flash_deal_applied = true
              AND  flash_deal_ends_at <= NOW()
            """, nativeQuery = true)
    List<EventEntity> findWithExpiredDiscount();

    @Query("""
            SELECT e FROM EventEntity e
            WHERE e.promoterId = :promoterId
              AND e.eventDate >= :from
              AND e.eventDate < :to
            ORDER BY e.eventDate ASC
            """)
    List<EventEntity> findByPromoterAndDateRange(
            @Param("promoterId") UUID promoterId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    boolean existsByIdAndPromoterId(UUID id, UUID promoterId);
}
