package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailEntityRecordId(UUID value) {

    public EmailEntityRecordId {
        Objects.requireNonNull(value, "value");
    }

    public static EmailEntityRecordId generate() {
        return new EmailEntityRecordId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
