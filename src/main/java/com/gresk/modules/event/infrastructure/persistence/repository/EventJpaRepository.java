package com.gresk.modules.event.infrastructure.persistence.repository;

import com.gresk.modules.event.infrastructure.persistence.entity.EventEntity;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface EventJpaRepository extends JpaRepository<EventEntity, UUID>, JpaSpecificationExecutor<EventEntity> {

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

    boolean existsByIdAndPromoterId(UUID id, UUID promoterId);

    @Query("""
            SELECT e FROM EventEntity e
            WHERE e.status = 'PUBLISHED' AND e.availableCapacity > 0 AND e.eventDate >= :from AND e.eventDate < :to""")
    Page<EventEntity> findOnSaleBetween(@Param("from") Instant from, @Param("to") Instant to, Pageable page);

    @Query("""
            SELECT e FROM EventEntity e
            WHERE e.status = 'PUBLISHED' AND e.eventDate >= :now
              AND (:city IS NULL OR e.venueCitySnapshot = :city)
              AND EXISTS (SELECT 1 FROM e.genres g WHERE g IN :genres)""")
    List<EventEntity> findUpcoming(@Param("city") String city, @Param("genres") Collection<MusicGenre> genres,
                                   @Param("now") Instant now, Pageable page);

    @Query("""
            SELECT DISTINCT a FROM EventEntity e JOIN e.artistIds a
            WHERE a IN :artistIds AND e.venueCitySnapshot = :city AND e.eventDate BETWEEN :from AND :to AND e.status = 'PUBLISHED'""")
    Set<UUID> findArtistsPlaying(@Param("artistIds") Collection<UUID> artistIds, @Param("city") String city,
                                 @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT e FROM EventEntity e
            WHERE e.promoterId = :promoterId AND e.eventDate >= :from AND e.eventDate < :to
            ORDER BY e.eventDate, e.id""")
    List<EventEntity> findByPromoter(@Param("promoterId") UUID promoterId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT e FROM EventEntity e
            WHERE e.status IN (PUBLISHED, SOLD_OUT) AND e.eventDate >= :from AND e.eventDate < :to
            ORDER BY e.eventDate, e.id""")
    List<EventEntity> findAnnounced(@Param("from") Instant from, @Param("to") Instant to);

    /** SQL nativo porque el margen de horas es de cada fila. */
    @Query(value = """
            SELECT id FROM events
            WHERE  status = 'PUBLISHED'
              AND  flash_deal_enabled = TRUE
              AND  flash_deal_applied = FALSE
              AND  available_capacity > 0
              AND  event_date > :now
              AND  (flash_deal_hours_threshold IS NULL
                    OR event_date <= CAST(:now AS TIMESTAMPTZ) + flash_deal_hours_threshold * INTERVAL '1 hour')
            ORDER BY event_date
            """, nativeQuery = true)
    List<UUID> findIdsWithDiscountDue(@Param("now") Instant now);

    @Query("SELECT e.id FROM EventEntity e WHERE e.status IN (PUBLISHED, SOLD_OUT) AND e.eventDate <= :limit ORDER BY e.eventDate")
    List<UUID> findIdsStartedBefore(@Param("limit") Instant limit);

    @Query("SELECT e.id FROM EventEntity e WHERE e.flashDealApplied = TRUE AND e.flashDealEndsAt <= :now")
    List<UUID> findIdsWithDiscountExpired(@Param("now") Instant now);
}
