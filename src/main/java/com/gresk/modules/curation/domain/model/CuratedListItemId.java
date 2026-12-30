package com.gresk.modules.curation.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CuratedListItemId(UUID value) {

    public CuratedListItemId {
        Objects.requireNonNull(value);
    }

    public static CuratedListItemId generate() {
        return new CuratedListItemId(UUID.randomUUID());
    }

    public static CuratedListItemId of(UUID value) {
        return new CuratedListItemId(value);
    }
}
