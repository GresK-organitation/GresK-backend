package com.gresk.modules.social.api.event;

import java.util.UUID;

/** Alguien ha empezado a seguir a otra persona, directamente o porque le han aceptado la solicitud. */
public record UserFollowedEvent(UUID followerId, UUID followeeId) {}
