package com.gresk.modules.artist.domain.model.roster;

import java.util.Objects;
import java.util.UUID;

public record BandMemberId(UUID value) {

    public BandMemberId {
        Objects.requireNonNull(value);
    }

    public static BandMemberId generate() {
        return new BandMemberId(UUID.randomUUID());
    }

    public static BandMemberId of(UUID value) {
        return new BandMemberId(value);
    }
}
