package com.gresk.modules.tastemaker.domain.model;

import java.util.Objects;
import java.util.UUID;

public record TastemakerId(UUID value) {

    public TastemakerId {
        Objects.requireNonNull(value);
    }

    public static TastemakerId generate() {
        return new TastemakerId(UUID.randomUUID());
    }

    public static TastemakerId of(UUID value) {
        return new TastemakerId(value);
    }
}
