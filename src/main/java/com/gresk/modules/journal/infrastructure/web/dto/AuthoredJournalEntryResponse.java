package com.gresk.modules.journal.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthoredJournalEntryResponse(JournalEntryResponse entry, @Schema(example = "Laura") String authorName) {}
