package com.gresk.modules.journal.infrastructure.web;

public record ReportedJournalEntryResponse(
        JournalEntryResponse entry,
        String authorName,
        long reportCount,
        String firstReportedAt
) {}
