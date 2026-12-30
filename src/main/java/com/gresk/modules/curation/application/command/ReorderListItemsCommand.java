package com.gresk.modules.curation.application.command;

import java.util.List;
import java.util.UUID;

/** @param itemIds todos los elementos de la lista, en el orden nuevo */
public record ReorderListItemsCommand(UUID listId, UUID userId, List<UUID> itemIds) {}
