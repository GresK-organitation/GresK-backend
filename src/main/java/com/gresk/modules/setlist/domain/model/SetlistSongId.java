package com.gresk.modules.setlist.domain.model;

import java.util.UUID;

public record SetlistSongId(UUID value) {

    public SetlistSongId {
        if (value == null) throw new IllegalArgumentException("SetlistSongId must not be null");
    }

    public static SetlistSongId generate() { return new SetlistSongId(UUID.randomUUID()); }

    public static SetlistSongId of(UUID value) { return new SetlistSongId(value); }

    public static SetlistSongId of(String value) {
        try { return new SetlistSongId(UUID.fromString(value)); }
        catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid SetlistSongId: " + value);
        }
    }

    @Override
    public String toString() { return value.toString(); }
}
