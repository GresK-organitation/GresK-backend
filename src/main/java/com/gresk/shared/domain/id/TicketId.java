package com.gresk.shared.domain.id;

import java.util.UUID;

public record TicketId(UUID value) {

    public TicketId {
        if (value == null) {
            throw new IllegalArgumentException("TicketId value must not be null");
        }
    }

    public static TicketId generate() {
        return new TicketId(UUID.randomUUID());
    }
}
