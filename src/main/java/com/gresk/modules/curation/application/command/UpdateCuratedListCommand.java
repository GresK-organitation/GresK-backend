package com.gresk.modules.curation.application.command;

import com.gresk.modules.curation.domain.model.ListVisibility;

import java.util.UUID;

public record UpdateCuratedListCommand(UUID listId, UUID userId, String title, String description, ListVisibility visibility) {}
