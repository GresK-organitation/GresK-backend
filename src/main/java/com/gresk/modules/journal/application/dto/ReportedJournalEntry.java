package com.gresk.modules.journal.application.dto;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.PendingJournalReport;

/** Una entrada con reportes sin revisar. */
public record ReportedJournalEntry(PendingJournalReport report, JournalEntry entry, String authorName) {}
