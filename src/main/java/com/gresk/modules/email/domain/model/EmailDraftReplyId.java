package com.gresk.modules.email.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EmailDraftReplyId(UUID value) {

    public EmailDraftReplyId {
        Objects.requireNonNull(value, "value");
    }

    public static EmailDraftReplyId generate() {
        return new EmailDraftReplyId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
