package com.gresk.modules.journal.domain.model;

import com.gresk.shared.domain.id.JournalEntryId;

import java.time.Instant;

/** Una entrada con reportes sin revisar. */
public record PendingJournalReport(JournalEntryId entryId, long reportCount, Instant firstReportedAt) {}
