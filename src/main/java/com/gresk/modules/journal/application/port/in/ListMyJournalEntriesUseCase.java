package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.shared.domain.PageResult;

/** Mi diario, por la fecha del concierto. */
public interface ListMyJournalEntriesUseCase {

    PageResult<JournalEntry> execute(ListMyJournalEntriesQuery query);
}
