package com.gresk.modules.show.application.command;

import com.gresk.modules.show.domain.model.valueobject.LogEntryType;

import java.util.List;
import java.util.UUID;

public record AddLogEntryCommand(UUID showId, UUID promoterId, LogEntryType type, String actor, String description, String relatedParty,
                                 List<String> attachmentAssetIds) {}
