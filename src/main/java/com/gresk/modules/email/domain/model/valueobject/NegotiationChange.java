package com.gresk.modules.email.domain.model.valueobject;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Una condición que pasa de un valor a otro: en qué correo y cuándo. */
public record NegotiationChange(String termKey, String label, String from, String to, UUID emailId, Instant at, String note) {

    public boolean isSameChangeAs(NegotiationChange other) {
        return termKey.equals(other.termKey) && Objects.equals(from, other.from) && Objects.equals(to, other.to);
    }
}
