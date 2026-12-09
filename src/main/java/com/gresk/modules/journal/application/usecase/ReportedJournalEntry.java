package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.PendingJournalReport;

public record ReportedJournalEntry(PendingJournalReport report, JournalEntry entry, String authorName) {}
