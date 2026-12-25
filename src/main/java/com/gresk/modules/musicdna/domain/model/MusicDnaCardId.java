package com.gresk.modules.musicdna.domain.model;

import java.util.Objects;
import java.util.UUID;

public record MusicDnaCardId(UUID value) {

    public MusicDnaCardId {
        Objects.requireNonNull(value, "El id de la carta es obligatorio");
    }

    public static MusicDnaCardId generate() {
        return new MusicDnaCardId(UUID.randomUUID());
    }
}
