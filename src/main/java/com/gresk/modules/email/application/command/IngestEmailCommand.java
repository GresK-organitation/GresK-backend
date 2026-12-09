package com.gresk.modules.email.application.command;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record IngestEmailCommand(
        UUID promoterId,
        String externalMessageId,
        String externalThreadId,
        String fromAddress,
        String fromName,
        List<String> toAddresses,
        String subject,
        String bodyText,
        String bodyHtml,
        String rawHeadersJson,
        Instant receivedAt,
        /** true si es un mensaje enviado por la promotora (etiqueta SENT de Gmail). */
        boolean outbound,
        /** Nombres de los adjuntos del mensaje (solo metadatos). */
        List<String> attachmentNames
) {
    public IngestEmailCommand {
        attachmentNames = attachmentNames != null ? List.copyOf(attachmentNames) : List.of();
    }

    /** Con sentido (recibido/enviado) pero sin adjuntos. */
    public IngestEmailCommand(UUID promoterId, String externalMessageId, String externalThreadId,
                              String fromAddress, String fromName, List<String> toAddresses,
                              String subject, String bodyText, String bodyHtml,
                              String rawHeadersJson, Instant receivedAt, boolean outbound) {
        this(promoterId, externalMessageId, externalThreadId, fromAddress, fromName, toAddresses,
                subject, bodyText, bodyHtml, rawHeadersJson, receivedAt, outbound, List.of());
    }

    /** Correo recibido (caso habitual). */
    public IngestEmailCommand(UUID promoterId, String externalMessageId, String externalThreadId,
                              String fromAddress, String fromName, List<String> toAddresses,
                              String subject, String bodyText, String bodyHtml,
                              String rawHeadersJson, Instant receivedAt) {
        this(promoterId, externalMessageId, externalThreadId, fromAddress, fromName, toAddresses,
                subject, bodyText, bodyHtml, rawHeadersJson, receivedAt, false, List.of());
    }
}
