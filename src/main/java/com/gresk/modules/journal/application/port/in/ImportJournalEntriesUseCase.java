package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.dto.BulkCreateResult;

import java.util.List;

/** Escribe varias entradas de golpe. Las que no valen no impiden guardar las demás. */
public interface ImportJournalEntriesUseCase {

    BulkCreateResult execute(List<CreateJournalEntryCommand> commands);
}
