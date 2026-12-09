package com.gresk.modules.musicdna.domain.model;

import java.util.UUID;

public record MusicDnaCardId(UUID value) {

    public MusicDnaCardId {
        if (value == null) throw new IllegalArgumentException("MusicDnaCardId must not be null");
    }

    public static MusicDnaCardId generate() { return new MusicDnaCardId(UUID.randomUUID()); }

    public static MusicDnaCardId of(UUID value) { return new MusicDnaCardId(value); }

    @Override
    public String toString() { return value.toString(); }
}
