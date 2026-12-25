package com.gresk.modules.curation.application.port.in;

import java.util.UUID;

/** Su dueño borra la lista. Lo que contenía sigue existiendo. */
public interface DeleteCuratedListUseCase {

    void execute(UUID listId, UUID userId);
}
