package com.gresk.modules.agenda.domain.model;

import java.util.Objects;
import java.util.UUID;

public record AgendaEntryId(UUID value) {

    public AgendaEntryId {
        Objects.requireNonNull(value, "value");
    }

    public static AgendaEntryId generate() {
        return new AgendaEntryId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
