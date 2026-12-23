package com.gresk.modules.journal.application.port.in;

import java.util.UUID;

/** Borra una entrada mía con sus fotos y vídeos. */
public interface DeleteJournalEntryUseCase {

    void execute(UUID entryId, UUID userId);
}
