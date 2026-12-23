package com.gresk.modules.journal.domain.model;

import java.util.Objects;
import java.util.UUID;

public record JournalMediaId(UUID value) {

    public JournalMediaId {
        Objects.requireNonNull(value, "El id de la foto o el vídeo es obligatorio");
    }

    public static JournalMediaId generate() {
        return new JournalMediaId(UUID.randomUUID());
    }
}
