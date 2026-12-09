package com.gresk.modules.tastemaker.domain.model;

import java.util.UUID;

public record RecommendationId(UUID value) {

    public RecommendationId {
        if (value == null) throw new IllegalArgumentException("RecommendationId cannot be null");
    }

    public static RecommendationId generate() {
        return new RecommendationId(UUID.randomUUID());
    }

    public static RecommendationId of(UUID value) {
        return new RecommendationId(value);
    }

    public static RecommendationId of(String value) {
        try {
            return new RecommendationId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid RecommendationId format: " + value, e);
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
