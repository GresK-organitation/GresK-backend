package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.domain.model.JournalEntry;

import java.util.UUID;

/** Lee una entrada mía o una que pueda ver de otra persona. */
public interface GetJournalEntryUseCase {

    JournalEntry execute(UUID entryId, UUID viewerId);
}
