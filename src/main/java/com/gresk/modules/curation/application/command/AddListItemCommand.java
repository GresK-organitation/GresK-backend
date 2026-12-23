package com.gresk.modules.curation.application.command;

import com.gresk.modules.curation.domain.model.ListedEntryType;

import java.util.UUID;

public record AddListItemCommand(UUID listId, UUID userId, ListedEntryType entryType, UUID entryId) {}
