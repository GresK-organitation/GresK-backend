package com.gresk.modules.tastemaker.application.port.in;

import java.util.UUID;

/** Un fan deja de seguir a un creador. */
public interface UnfollowTastemakerUseCase {

    void execute(UUID tastemakerId, UUID userId);
}
