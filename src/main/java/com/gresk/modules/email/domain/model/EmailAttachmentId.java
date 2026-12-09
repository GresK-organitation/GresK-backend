package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailAttachmentId(UUID value) {

    public EmailAttachmentId {
        Objects.requireNonNull(value, "EmailAttachmentId value must not be null");
    }

    public static EmailAttachmentId generate() {
        return new EmailAttachmentId(UUID.randomUUID());
    }

    public static EmailAttachmentId of(UUID value) {
        return new EmailAttachmentId(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
