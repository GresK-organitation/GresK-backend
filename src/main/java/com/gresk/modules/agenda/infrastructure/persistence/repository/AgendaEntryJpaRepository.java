package com.gresk.modules.agenda.infrastructure.persistence.repository;

import com.gresk.modules.agenda.infrastructure.persistence.entity.AgendaEntryEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgendaEntryJpaRepository extends JpaRepository<AgendaEntryEntity, UUID> {

    Optional<AgendaEntryEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    @Query("""
            SELECT e FROM AgendaEntryEntity e
            WHERE e.promoterId = :promoterId AND e.startAt >= :from AND e.startAt < :to
              AND e.recurrenceFrequency IS NULL AND e.cancelled = false
            ORDER BY e.startAt, e.id""")
    List<AgendaEntryEntity> findSingle(@Param("promoterId") UUID promoterId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT e FROM AgendaEntryEntity e
            WHERE e.promoterId = :promoterId AND e.startAt < :to
              AND e.recurrenceFrequency IS NOT NULL AND (e.recurrenceUntil IS NULL OR e.recurrenceUntil >= :from)
            ORDER BY e.startAt, e.id""")
    List<AgendaEntryEntity> findSeries(@Param("promoterId") UUID promoterId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT e.seriesId AS seriesId, e.exceptionDate AS date FROM AgendaEntryEntity e WHERE e.seriesId IN :seriesIds")
    List<ReplacedOccurrence> findReplacedOccurrences(@Param("seriesIds") Collection<UUID> seriesIds);

    interface ReplacedOccurrence {
        UUID getSeriesId();

        Instant getDate();
    }

    @Query("""
            SELECT e FROM AgendaEntryEntity e
            WHERE e.promoterId = :promoterId AND e.startAt >= :from AND e.startAt < :to
              AND e.recurrenceFrequency IS NULL AND e.seriesId IS NULL
              AND NOT EXISTS (SELECT m.id FROM CalendarEventMappingEntity m WHERE m.accountId = :accountId AND m.localEntryId = e.id)
            ORDER BY e.startAt, e.id""")
    List<AgendaEntryEntity> findNotIn(@Param("accountId") UUID accountId, @Param("promoterId") UUID promoterId,
                                      @Param("from") Instant from, @Param("to") Instant to, Pageable limit);

    @Query(value = """
            SELECT * FROM agenda_entries
            WHERE reminder_minutes_before IS NOT NULL AND reminder_sent = false AND completed = false AND is_cancelled = false
              AND start_at > :startedAfter
              AND start_at <= CAST(:now AS timestamptz) + (reminder_minutes_before * INTERVAL '1 minute')
            ORDER BY start_at
            LIMIT :limit""", nativeQuery = true)
    List<AgendaEntryEntity> findDueReminders(@Param("now") Instant now, @Param("startedAfter") Instant startedAfter, @Param("limit") int limit);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM AgendaEntryEntity e WHERE e.seriesId = :seriesId AND e.exceptionDate >= :from AND e.exceptionDate < :to")
    void deleteReplacedOccurrences(@Param("seriesId") UUID seriesId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT e FROM AgendaEntryEntity e
            WHERE e.promoterId = :promoterId AND e.linkedEntityType = LinkedEntityType.EVENT AND e.linkedEntityId = :eventId
              AND e.type = EntryType.TASK AND e.completed = false AND e.cancelled = false
            ORDER BY e.startAt NULLS LAST, e.id""")
    List<AgendaEntryEntity> findOpenTasks(@Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId, Limit limit);
}
