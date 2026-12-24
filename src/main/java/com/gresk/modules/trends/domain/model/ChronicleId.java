package com.gresk.modules.trends.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ChronicleId(UUID value) {

    public ChronicleId {
        Objects.requireNonNull(value);
    }

    public static ChronicleId generate() {
        return new ChronicleId(UUID.randomUUID());
    }

    public static ChronicleId of(UUID value) {
        return new ChronicleId(value);
    }
}
