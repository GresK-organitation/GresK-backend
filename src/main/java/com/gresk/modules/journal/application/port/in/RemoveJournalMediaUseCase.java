package com.gresk.modules.journal.application.port.in;

import java.util.UUID;

/** Quita una foto o un vídeo de una entrada mía. No falla si ya no estaba. */
public interface RemoveJournalMediaUseCase {

    void execute(UUID entryId, UUID userId, UUID mediaId);
}
