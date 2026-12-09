package com.gresk.modules.setlist.domain.model;

import java.util.UUID;

public record SetlistId(UUID value) {

    public SetlistId {
        if (value == null) throw new IllegalArgumentException("SetlistId must not be null");
    }

    public static SetlistId generate() { return new SetlistId(UUID.randomUUID()); }

    public static SetlistId of(UUID value) { return new SetlistId(value); }

    public static SetlistId of(String value) {
        try { return new SetlistId(UUID.fromString(value)); }
        catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid SetlistId: " + value);
        }
    }

    @Override
    public String toString() { return value.toString(); }
}
