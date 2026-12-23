package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.port.in.ReportJournalEntryUseCase;
import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReportJournalEntryService implements ReportJournalEntryUseCase {

    private final JournalAccess access;
    private final JournalReportRepository reports;

    @Override
    public void execute(UUID entryId, UUID reporterId) {
        UserId reporter = UserId.of(reporterId);
        JournalEntry entry = access.visible(entryId, reporterId);
        if (entry.belongsTo(reporter)) throw new InvalidJournalEntryException("No puedes reportar tu propia entrada.");
        reports.report(entry.getId(), reporter);
    }
}
