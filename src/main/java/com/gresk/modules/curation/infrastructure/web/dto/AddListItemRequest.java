package com.gresk.modules.curation.infrastructure.web.dto;

import com.gresk.modules.curation.domain.model.ListedEntryType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddListItemRequest(@NotNull ListedEntryType entryType, @NotNull UUID entryId) {}
