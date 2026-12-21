package com.gresk.modules.journal.infrastructure.persistence.repository;

import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface JournalEntryJpaRepository
        extends JpaRepository<JournalEntryEntity, UUID>,
                JpaSpecificationExecutor<JournalEntryEntity> {

    @Query("""
            select e from JournalEntryEntity e
            where e.userId in :authors
              and e.visibility = :visibility
              and e.source = :source
              and e.createdAt >= :since
              and e.media is not empty
              and not exists (
                  select r.id from JournalEntryReportEntity r
                  where r.entryId = e.id and (r.reporterId = :viewer or r.status = :removed))
            order by e.createdAt desc
            """)
    List<JournalEntryEntity> findRecentWithMedia(@Param("authors") List<UUID> authors,
                                                 @Param("since") Instant since,
                                                 @Param("viewer") UUID viewer,
                                                 @Param("visibility") JournalVisibility visibility,
                                                 @Param("source") JournalEntrySource source,
                                                 @Param("removed") JournalReportStatus removed,
                                                 Limit limit);

    @Query("""
            select e from JournalEntryEntity e
            where e.eventId = :eventId
              and (e.userId = :viewer
                   or (e.userId in :authors and e.visibility = :visibility and e.source = :source))
              and e.media is not empty
              and not exists (
                  select r.id from JournalEntryReportEntity r
                  where r.entryId = e.id and (r.reporterId = :viewer or r.status = :removed))
            order by e.createdAt desc
            """)
    List<JournalEntryEntity> findEventMedia(@Param("eventId") UUID eventId,
                                            @Param("authors") List<UUID> authors,
                                            @Param("viewer") UUID viewer,
                                            @Param("visibility") JournalVisibility visibility,
                                            @Param("source") JournalEntrySource source,
                                            @Param("removed") JournalReportStatus removed,
                                            Limit limit);
}
