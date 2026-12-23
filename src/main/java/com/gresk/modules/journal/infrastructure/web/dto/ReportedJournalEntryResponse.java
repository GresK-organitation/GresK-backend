package com.gresk.modules.journal.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record ReportedJournalEntryResponse(JournalEntryResponse entry, @Schema(example = "Laura") String authorName,
                                           @Schema(example = "3") long reportCount, Instant firstReportedAt) {}
