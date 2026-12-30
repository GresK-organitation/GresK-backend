package com.gresk.modules.agenda.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CalendarSyncAccountId(UUID value) {

    public CalendarSyncAccountId {
        Objects.requireNonNull(value, "value");
    }

    public static CalendarSyncAccountId generate() {
        return new CalendarSyncAccountId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
