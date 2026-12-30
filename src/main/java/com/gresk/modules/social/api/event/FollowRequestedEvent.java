package com.gresk.modules.social.api.event;

import java.util.UUID;

/** Alguien ha pedido seguir una cuenta privada. */
public record FollowRequestedEvent(UUID requesterId, UUID targetId) {}
