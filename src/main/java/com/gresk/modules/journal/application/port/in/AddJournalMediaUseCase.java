package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.command.AddJournalMediaCommand;
import com.gresk.modules.journal.domain.model.JournalEntry;

/** Añade una foto o un vídeo corto a una entrada mía. */
public interface AddJournalMediaUseCase {

    JournalEntry execute(AddJournalMediaCommand command);
}
