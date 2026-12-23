package com.gresk.modules.show.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ShowId(UUID value) {

    public ShowId {
        Objects.requireNonNull(value, "ShowId value must not be null");
    }

    public static ShowId generate() {
        return new ShowId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
