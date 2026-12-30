package com.gresk.modules.curation.application.command;

import com.gresk.modules.curation.domain.model.ListVisibility;

import java.util.UUID;

/** @param visibility si falta, la lista es privada */
public record CreateCuratedListCommand(UUID ownerId, String title, String description, ListVisibility visibility) {}
