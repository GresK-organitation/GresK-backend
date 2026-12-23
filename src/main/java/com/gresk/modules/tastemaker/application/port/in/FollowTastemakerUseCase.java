package com.gresk.modules.tastemaker.application.port.in;

import java.util.UUID;

/** Un fan sigue a un creador en activo. Repetirlo no cambia nada. */
public interface FollowTastemakerUseCase {

    void execute(UUID tastemakerId, UUID userId);
}
