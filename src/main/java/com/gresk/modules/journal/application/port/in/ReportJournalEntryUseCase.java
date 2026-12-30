package com.gresk.modules.journal.application.port.in;

import java.util.UUID;

/** Reporta una entrada de otra persona: dejo de verla en Inicio y en la ficha del concierto, y un administrador la revisa. */
public interface ReportJournalEntryUseCase {

    void execute(UUID entryId, UUID reporterId);
}
