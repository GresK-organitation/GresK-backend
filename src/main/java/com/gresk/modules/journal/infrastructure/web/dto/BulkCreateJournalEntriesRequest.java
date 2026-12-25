package com.gresk.modules.journal.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BulkCreateJournalEntriesRequest(@NotEmpty @Size(max = 100) List<@Valid @NotNull CreateJournalEntryRequest> entries) {}
