package com.gresk.modules.curation.application.port.in;

import java.util.UUID;

/** Un fan sigue una lista que puede ver. Repetirlo no cambia nada. */
public interface FollowListUseCase {

    void execute(UUID listId, UUID userId);
}
