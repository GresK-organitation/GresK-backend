package com.gresk.modules.curation.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CuratedListId(UUID value) {

    public CuratedListId {
        Objects.requireNonNull(value);
    }

    public static CuratedListId generate() {
        return new CuratedListId(UUID.randomUUID());
    }

    public static CuratedListId of(UUID value) {
        return new CuratedListId(value);
    }
}
