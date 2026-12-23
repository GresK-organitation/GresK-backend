package com.gresk.modules.artist.domain.model.documents;

import java.util.Objects;
import java.util.UUID;

public record DocumentExpiryAlertId(UUID value) {

    public DocumentExpiryAlertId {
        Objects.requireNonNull(value);
    }

    public static DocumentExpiryAlertId generate() {
        return new DocumentExpiryAlertId(UUID.randomUUID());
    }

    public static DocumentExpiryAlertId of(UUID value) {
        return new DocumentExpiryAlertId(value);
    }
}
