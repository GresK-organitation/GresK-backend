package com.gresk.modules.trends.domain.model;

import java.util.Objects;
import java.util.UUID;

public record FeedSourceId(UUID value) {

    public FeedSourceId {
        Objects.requireNonNull(value);
    }

    public static FeedSourceId generate() {
        return new FeedSourceId(UUID.randomUUID());
    }

    public static FeedSourceId of(UUID value) {
        return new FeedSourceId(value);
    }
}
