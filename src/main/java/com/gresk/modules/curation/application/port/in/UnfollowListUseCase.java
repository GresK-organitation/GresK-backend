package com.gresk.modules.curation.application.port.in;

import java.util.UUID;

/** Un fan deja de seguir una lista, aunque ya no la pueda ver. */
public interface UnfollowListUseCase {

    void execute(UUID listId, UUID userId);
}
