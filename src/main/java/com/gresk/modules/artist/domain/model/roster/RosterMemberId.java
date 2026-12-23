package com.gresk.modules.artist.domain.model.roster;

import java.util.Objects;
import java.util.UUID;

public record RosterMemberId(UUID value) {

    public RosterMemberId {
        Objects.requireNonNull(value);
    }

    public static RosterMemberId generate() {
        return new RosterMemberId(UUID.randomUUID());
    }

    public static RosterMemberId of(UUID value) {
        return new RosterMemberId(value);
    }
}
