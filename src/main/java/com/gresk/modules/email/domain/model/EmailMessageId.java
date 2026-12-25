package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailMessageId(UUID value) {

    public EmailMessageId {
        Objects.requireNonNull(value, "value");
    }

    public static EmailMessageId generate() {
        return new EmailMessageId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
