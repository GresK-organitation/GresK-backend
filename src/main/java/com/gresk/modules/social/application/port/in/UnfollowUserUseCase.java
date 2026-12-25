package com.gresk.modules.social.application.port.in;

import java.util.UUID;

/** Deja de seguir a una persona o retira la solicitud pendiente. No falla si no había ninguna de las dos cosas. */
public interface UnfollowUserUseCase {

    void execute(UUID followerId, UUID followeeId);
}
