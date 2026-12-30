package com.gresk.modules.journal.infrastructure.persistence.repository;

import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryReportEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface JournalEntryReportJpaRepository extends JpaRepository<JournalEntryReportEntity, UUID> {

    boolean existsByEntryIdAndStatus(UUID entryId, JournalReportStatus status);

    @Modifying
    @Query(value = """
            INSERT INTO journal_entry_reports (id, entry_id, reporter_id, status, created_at)
            VALUES (:id, :entry, :reporter, 'PENDING', :now)
            ON CONFLICT (entry_id, reporter_id) DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("id") UUID id, @Param("entry") UUID entryId, @Param("reporter") UUID reporterId, @Param("now") Instant now);

    @Query(value = """
            SELECT r.entryId AS entryId, COUNT(r) AS reportCount, MIN(r.createdAt) AS firstReportedAt
            FROM JournalEntryReportEntity r WHERE r.status = PENDING
            GROUP BY r.entryId ORDER BY MIN(r.createdAt), r.entryId""",
            countQuery = "SELECT COUNT(DISTINCT r.entryId) FROM JournalEntryReportEntity r WHERE r.status = PENDING")
    Page<PendingReportRow> findPending(Pageable page);

    @Modifying
    @Query("""
            UPDATE JournalEntryReportEntity r
            SET r.status = :status, r.resolvedAt = :now, r.resolvedBy = :admin, r.version = r.version + 1
            WHERE r.entryId = :entry AND r.status = PENDING""")
    int resolvePending(@Param("entry") UUID entryId, @Param("status") JournalReportStatus status, @Param("admin") UUID adminId,
                       @Param("now") Instant now);

    interface PendingReportRow {

        UUID getEntryId();

        long getReportCount();

        Instant getFirstReportedAt();
    }
}
