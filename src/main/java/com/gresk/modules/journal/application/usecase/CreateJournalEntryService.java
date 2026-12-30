package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.api.event.JournalEntryCreatedEvent;
import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.port.in.CreateJournalEntryUseCase;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateJournalEntryService implements CreateJournalEntryUseCase {

    private final JournalEntryRepository entries;
    private final JournalContentFactory contents;
    private final ApplicationEventPublisher events;

    @Override
    public JournalEntry execute(CreateJournalEntryCommand command) {
        JournalEntry entry = entries.save(
                JournalEntry.create(UserId.of(command.userId()), command.source(), contents.from(command.sheet())));
        events.publishEvent(new JournalEntryCreatedEvent(command.userId()));
        return entry;
    }
}
