package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.command.UpdateJournalEntryCommand;
import com.gresk.modules.journal.domain.model.JournalEntry;

/** Sustituye todo el contenido de una entrada mía. Las fotos y los vídeos no cambian. */
public interface UpdateJournalEntryUseCase {

    JournalEntry execute(UpdateJournalEntryCommand command);
}
