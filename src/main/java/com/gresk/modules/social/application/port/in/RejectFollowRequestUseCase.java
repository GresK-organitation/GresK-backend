package com.gresk.modules.social.application.port.in;

import java.util.UUID;

/** Rechaza la solicitud de quien quiere seguirme. Puede volver a pedirlo. */
public interface RejectFollowRequestUseCase {

    void reject(UUID targetId, UUID requesterId);
}
