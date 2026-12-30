package com.gresk.modules.journal.infrastructure.persistence.adapter;

import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.journal.infrastructure.persistence.repository.JournalEntryReportJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JournalReportPersistenceAdapter implements JournalReportRepository {

    private final JournalEntryReportJpaRepository jpa;

    @Override
    @Transactional
    public void report(JournalEntryId entryId, UserId reporterId) {
        jpa.insertIfMissing(UUID.randomUUID(), entryId.value(), reporterId.value(), Instant.now());
    }

    @Override
    public boolean isRemoved(JournalEntryId entryId) {
        return jpa.existsByEntryIdAndStatus(entryId.value(), JournalReportStatus.REMOVED);
    }

    @Override
    public PageResult<PendingJournalReport> findPending(PageQuery page) {
        return Pages.toResult(jpa.findPending(Pages.toPageable(page)), page,
                row -> new PendingJournalReport(JournalEntryId.of(row.getEntryId()), row.getReportCount(), row.getFirstReportedAt()));
    }

    @Override
    @Transactional
    public int resolvePending(JournalEntryId entryId, JournalReportStatus status, UserId adminId) {
        return jpa.resolvePending(entryId.value(), status, adminId.value(), Instant.now());
    }
}
