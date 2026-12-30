package com.gresk.modules.email.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record NegotiationResponse(
        String threadId,
        String subject,
        String summary,
        String status,
        List<Term> terms,
        List<Change> changes,
        List<String> openPoints,
        int messageCount,
        /** Último email del hilo: sirve para abrir la conversación desde la lista de la producción. */
        UUID lastEmailId,
        Instant lastEmailAt,
        Instant updatedAt
) {
    public record Term(String key, String label, String value, String status, String proposedBy,
                       UUID sourceEmailId, Instant updatedAt) {}

    public record Change(String termKey, String label, String from, String to,
                         UUID emailId, Instant at, String note) {}
}
