package com.gresk.modules.email.infrastructure.adapter.ai;

import com.gresk.modules.email.domain.model.EmailMessage;

/** Representación compacta de un email para los prompts de clasificación. */
final class EmailPromptFormatter {

    private static final int MAX_BODY_CHARS = 4000;

    private EmailPromptFormatter() {}

    static String format(EmailMessage message) {
        return "De: " + nullSafe(message.getFromName()) + " <" + message.getFromAddress() + ">\n"
                + "Asunto: " + nullSafe(message.getSubject()) + "\n"
                + attachments(message)
                + "\n"
                + truncate(nullSafe(message.getBodyText()));
    }

    /** Línea con los nombres de los adjuntos (solo metadatos), vacía si no hay. */
    private static String attachments(EmailMessage message) {
        return message.getAttachmentNames().isEmpty() ? ""
                : "Adjuntos: " + String.join(", ", message.getAttachmentNames()) + "\n";
    }

    private static String truncate(String body) {
        return body.length() <= MAX_BODY_CHARS ? body : body.substring(0, MAX_BODY_CHARS) + "\n[...]";
    }

    private static String nullSafe(String value) {
        return value != null ? value : "";
    }
}
