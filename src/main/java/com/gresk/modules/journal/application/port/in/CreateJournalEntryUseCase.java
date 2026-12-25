package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.domain.model.JournalEntry;

/** Escribe una entrada en mi diario. */
public interface CreateJournalEntryUseCase {

    JournalEntry execute(CreateJournalEntryCommand command);
}
