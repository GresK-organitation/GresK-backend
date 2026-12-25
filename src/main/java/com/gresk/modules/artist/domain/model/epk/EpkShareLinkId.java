package com.gresk.modules.artist.domain.model.epk;

import java.util.Objects;
import java.util.UUID;

public record EpkShareLinkId(UUID value) {

    public EpkShareLinkId {
        Objects.requireNonNull(value);
    }

    public static EpkShareLinkId generate() {
        return new EpkShareLinkId(UUID.randomUUID());
    }

    public static EpkShareLinkId of(UUID value) {
        return new EpkShareLinkId(value);
    }
}
