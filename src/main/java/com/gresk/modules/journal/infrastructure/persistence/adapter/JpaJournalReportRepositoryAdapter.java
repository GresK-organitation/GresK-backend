package com.gresk.modules.journal.infrastructure.persistence.adapter;

import com.gresk.modules.journal.domain.model.JournalEntryId;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryReportEntity;
import com.gresk.modules.journal.infrastructure.persistence.repository.JournalEntryReportJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaJournalReportRepositoryAdapter implements JournalReportRepository {

    private final JournalEntryReportJpaRepository repo;

    @Override
    @Transactional
    public void report(JournalEntryId entryId, UserId reporterId) {
        if (repo.existsByEntryIdAndReporterId(entryId.value(), reporterId.value())) return;
        repo.save(JournalEntryReportEntity.builder()
                .id(UUID.randomUUID())
                .entryId(entryId.value())
                .reporterId(reporterId.value())
                .status(JournalReportStatus.PENDING)
                .createdAt(Instant.now())
                .build());
    }

    @Override
    public boolean isRemoved(JournalEntryId entryId) {
        return repo.existsByEntryIdAndStatus(entryId.value(), JournalReportStatus.REMOVED);
    }

    @Override
    public List<PendingJournalReport> findPending() {
        Map<UUID, List<JournalEntryReportEntity>> byEntry =
                repo.findByStatusOrderByCreatedAtAsc(JournalReportStatus.PENDING).stream()
                        .collect(Collectors.groupingBy(
                                JournalEntryReportEntity::getEntryId, LinkedHashMap::new, Collectors.toList()));
        return byEntry.entrySet().stream()
                .map(e -> new PendingJournalReport(
                        JournalEntryId.of(e.getKey().toString()),
                        e.getValue().size(),
                        e.getValue().get(0).getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional
    public int resolvePending(JournalEntryId entryId, JournalReportStatus status, UserId adminId) {
        List<JournalEntryReportEntity> pending =
                repo.findByEntryIdAndStatus(entryId.value(), JournalReportStatus.PENDING);
        Instant now = Instant.now();
        pending.forEach(r -> {
            r.setStatus(status);
            r.setResolvedAt(now);
            r.setResolvedBy(adminId.value());
        });
        repo.saveAll(pending);
        return pending.size();
    }
}
