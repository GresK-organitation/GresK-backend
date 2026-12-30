package com.gresk.modules.social.application.port.in;

import java.util.UUID;

/** Acepta la solicitud de quien quiere seguirme. */
public interface AcceptFollowRequestUseCase {

    void accept(UUID targetId, UUID requesterId);
}
