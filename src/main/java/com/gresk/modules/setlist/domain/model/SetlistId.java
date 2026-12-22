package com.gresk.modules.setlist.domain.model;

import java.util.Objects;
import java.util.UUID;

public record SetlistId(UUID value) {

    public SetlistId {
        Objects.requireNonNull(value, "Falta el id del setlist");
    }

    public static SetlistId generate() {
        return new SetlistId(UUID.randomUUID());
    }
}
