package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailAttachmentId(UUID value) {

    public EmailAttachmentId {
        Objects.requireNonNull(value, "value");
    }

    public static EmailAttachmentId generate() {
        return new EmailAttachmentId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
