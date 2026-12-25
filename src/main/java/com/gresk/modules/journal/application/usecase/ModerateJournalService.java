package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.dto.ReportedJournalEntry;
import com.gresk.modules.journal.application.port.in.ListJournalReportsUseCase;
import com.gresk.modules.journal.application.port.in.ResolveJournalReportsUseCase;
import com.gresk.modules.journal.domain.exception.JournalReportNotFoundException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ModerateJournalService implements ListJournalReportsUseCase, ResolveJournalReportsUseCase {

    private final JournalReportRepository reports;
    private final JournalEntryRepository entries;
    private final JournalAuthors authors;

    @Override
    @Transactional(readOnly = true)
    public PageResult<ReportedJournalEntry> execute(PageQuery page) {
        PageResult<PendingJournalReport> pending = reports.findPending(page);
        Map<JournalEntryId, JournalEntry> reported = entries.findAllById(pending.map(PendingJournalReport::entryId).content()).stream()
                .collect(Collectors.toMap(JournalEntry::getId, Function.identity()));
        Map<UserId, String> names = authors.namesOf(reported.values());
        return pending.map(report -> {
            JournalEntry entry = reported.get(report.entryId());
            return new ReportedJournalEntry(report, entry, names.get(entry.getUserId()));
        });
    }

    @Override
    public void remove(UUID entryId, UUID adminId) {
        resolve(entryId, JournalReportStatus.REMOVED, adminId);
    }

    @Override
    public void dismiss(UUID entryId, UUID adminId) {
        resolve(entryId, JournalReportStatus.DISMISSED, adminId);
    }

    private void resolve(UUID entryId, JournalReportStatus status, UUID adminId) {
        if (reports.resolvePending(JournalEntryId.of(entryId), status, UserId.of(adminId)) == 0) throw new JournalReportNotFoundException();
    }
}
