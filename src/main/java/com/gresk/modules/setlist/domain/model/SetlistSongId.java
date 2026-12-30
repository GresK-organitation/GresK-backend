package com.gresk.modules.setlist.domain.model;

import java.util.Objects;
import java.util.UUID;

public record SetlistSongId(UUID value) {

    public SetlistSongId {
        Objects.requireNonNull(value, "Falta el id de la canción");
    }

    public static SetlistSongId generate() {
        return new SetlistSongId(UUID.randomUUID());
    }
}
