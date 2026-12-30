package com.gresk.modules.social.domain.model;

import java.util.Objects;
import java.util.UUID;

public record FollowRequestId(UUID value) {

    public FollowRequestId {
        Objects.requireNonNull(value, "El id de la solicitud es obligatorio");
    }

    public static FollowRequestId generate() {
        return new FollowRequestId(UUID.randomUUID());
    }
}
