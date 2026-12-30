package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.dto.ReportedJournalEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Entradas con reportes sin revisar; la que lleva más tiempo esperando, primero. */
public interface ListJournalReportsUseCase {

    PageResult<ReportedJournalEntry> execute(PageQuery page);
}
