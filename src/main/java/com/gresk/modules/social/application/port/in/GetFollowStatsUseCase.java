package com.gresk.modules.social.application.port.in;

import com.gresk.modules.social.application.dto.FollowStats;

import java.util.UUID;

/** Contadores de una persona y si la sigo o me sigue. Los contadores se ven también en las cuentas privadas. */
public interface GetFollowStatsUseCase {

    FollowStats execute(UUID viewerId, UUID userId);
}
