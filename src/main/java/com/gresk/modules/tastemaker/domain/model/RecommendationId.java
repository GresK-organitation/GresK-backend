package com.gresk.modules.tastemaker.domain.model;

import java.util.Objects;
import java.util.UUID;

public record RecommendationId(UUID value) {

    public RecommendationId {
        Objects.requireNonNull(value);
    }

    public static RecommendationId generate() {
        return new RecommendationId(UUID.randomUUID());
    }

    public static RecommendationId of(UUID value) {
        return new RecommendationId(value);
    }
}
