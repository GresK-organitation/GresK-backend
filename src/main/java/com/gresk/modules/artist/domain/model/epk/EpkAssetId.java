package com.gresk.modules.artist.domain.model.epk;

import java.util.Objects;
import java.util.UUID;

public record EpkAssetId(UUID value) {

    public EpkAssetId {
        Objects.requireNonNull(value);
    }

    public static EpkAssetId generate() {
        return new EpkAssetId(UUID.randomUUID());
    }

    public static EpkAssetId of(UUID value) {
        return new EpkAssetId(value);
    }
}
