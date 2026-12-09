package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryId;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportJournalEntryUseCase {

    private final GetJournalEntryUseCase  getJournalEntryUseCase;
    private final JournalReportRepository reportRepository;

    @Transactional
    public void execute(String entryId, String reporterId) {
        // Solo se puede reportar lo que se puede ver (una entrada privada responde 403).
        JournalEntry entry = getJournalEntryUseCase.execute(entryId, reporterId);
        UserId reporter = UserId.from(reporterId);
        if (entry.getUserId().equals(reporter)) {
            throw new InvalidJournalEntryException("No puedes reportar tu propia entrada");
        }
        reportRepository.report(JournalEntryId.of(entryId), reporter);
    }
}
