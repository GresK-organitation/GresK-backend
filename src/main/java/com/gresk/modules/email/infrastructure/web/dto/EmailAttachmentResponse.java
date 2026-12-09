package com.gresk.modules.email.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

/** emailSubject y sender solo se rellenan al listar los documentos de una producción. */
public record EmailAttachmentResponse(
        UUID id,
        UUID emailId,
        String filename,
        String mimeType,
        long sizeBytes,
        String kind,
        String reviewStatus,
        Instant reviewedAt,
        Instant createdAt,
        /** Motivo del bloqueo cuando reviewStatus = BLOCKED. */
        String blockReason,
        String emailSubject,
        String sender
) {}
