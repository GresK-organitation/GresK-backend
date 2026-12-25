package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.domain.model.CuratedList;

import java.util.UUID;

/** Su dueño quita un elemento. */
public interface RemoveListItemUseCase {

    CuratedList execute(UUID listId, UUID userId, UUID itemId);
}
