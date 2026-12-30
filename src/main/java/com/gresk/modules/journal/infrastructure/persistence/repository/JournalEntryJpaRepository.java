package com.gresk.modules.journal.infrastructure.persistence.repository;

import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface JournalEntryJpaRepository extends JpaRepository<JournalEntryEntity, UUID>, JpaSpecificationExecutor<JournalEntryEntity> {

    @Query("""
            SELECT e FROM JournalEntryEntity e
            WHERE e.userId IN :authors AND e.visibility = PUBLIC AND e.source = MANUAL AND e.createdAt >= :since AND e.media IS NOT EMPTY
              AND NOT EXISTS (SELECT r.id FROM JournalEntryReportEntity r
                              WHERE r.entryId = e.id AND (r.reporterId = :viewer OR r.status = REMOVED))
            ORDER BY e.createdAt DESC, e.id""")
    List<JournalEntryEntity> findRecentWithMedia(@Param("authors") Collection<UUID> authors, @Param("since") Instant since,
                                                 @Param("viewer") UUID viewer, Limit limit);

    @Query("""
            SELECT e FROM JournalEntryEntity e
            WHERE e.eventId = :eventId AND e.media IS NOT EMPTY
              AND (e.userId = :viewer OR (e.userId IN :authors AND e.visibility = PUBLIC AND e.source = MANUAL))
              AND NOT EXISTS (SELECT r.id FROM JournalEntryReportEntity r
                              WHERE r.entryId = e.id AND (r.reporterId = :viewer OR r.status = REMOVED))
            ORDER BY e.createdAt DESC, e.id""")
    List<JournalEntryEntity> findEventMedia(@Param("eventId") UUID eventId, @Param("authors") Collection<UUID> authors,
                                            @Param("viewer") UUID viewer, Limit limit);
}
