package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailRiderVersionId(UUID value) {

    public EmailRiderVersionId {
        Objects.requireNonNull(value, "value");
    }

    public static EmailRiderVersionId generate() {
        return new EmailRiderVersionId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
