package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.exception.JournalEntryNotFoundException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryId;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/** Revisión de reportes por un administrador: retirar la entrada o descartar los reportes. */
@Service
@RequiredArgsConstructor
public class ModerateJournalReportsUseCase {

    private final JournalReportRepository reportRepository;
    private final JournalEntryRepository  journalEntryRepository;
    private final UserDirectoryPort       userDirectoryPort;

    @Transactional(readOnly = true)
    public List<ReportedJournalEntry> pending() {
        return reportRepository.findPending().stream()
                .map(report -> {
                    JournalEntry entry = journalEntryRepository.findById(report.entryId()).orElse(null);
                    if (entry == null) return null;
                    String author = userDirectoryPort.findSummaries(List.of(entry.getUserId())).stream()
                            .findFirst().map(u -> u.name()).orElse(null);
                    return new ReportedJournalEntry(report, entry, author);
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional
    public void resolve(String entryId, boolean remove, String adminId) {
        JournalReportStatus status = remove ? JournalReportStatus.REMOVED : JournalReportStatus.DISMISSED;
        int resolved = reportRepository.resolvePending(JournalEntryId.of(entryId), status, UserId.from(adminId));
        if (resolved == 0) {
            throw new JournalEntryNotFoundException("No hay reportes pendientes para la entrada " + entryId);
        }
    }
}
