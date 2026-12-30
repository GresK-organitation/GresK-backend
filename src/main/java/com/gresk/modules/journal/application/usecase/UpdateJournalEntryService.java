package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.command.UpdateJournalEntryCommand;
import com.gresk.modules.journal.application.port.in.UpdateJournalEntryUseCase;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateJournalEntryService implements UpdateJournalEntryUseCase {

    private final JournalEntryRepository entries;
    private final JournalAccess access;
    private final JournalContentFactory contents;

    @Override
    public JournalEntry execute(UpdateJournalEntryCommand command) {
        JournalEntry entry = access.owned(command.entryId(), command.userId());
        entry.update(contents.from(command.sheet()));
        return entries.save(entry);
    }
}
