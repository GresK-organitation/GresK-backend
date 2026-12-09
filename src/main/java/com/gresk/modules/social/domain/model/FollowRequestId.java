package com.gresk.modules.social.domain.model;

import java.util.UUID;

public record FollowRequestId(UUID value) {

    public FollowRequestId {
        if (value == null) throw new IllegalArgumentException("FollowRequestId must not be null");
    }

    public static FollowRequestId generate() { return new FollowRequestId(UUID.randomUUID()); }

    public static FollowRequestId of(UUID value) { return new FollowRequestId(value); }

    @Override
    public String toString() { return value.toString(); }
}
