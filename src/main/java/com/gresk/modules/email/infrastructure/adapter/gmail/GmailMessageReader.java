package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartHeader;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail.AttachmentRef;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Traduce un mensaje de Gmail, que es un árbol de partes MIME, a lo que entiende el módulo. */
@Component
class GmailMessageReader {

    private static final String DRAFT = "DRAFT";
    private static final String SENT = "SENT";

    /** Vacío si es un borrador de Gmail: no es ni recibido ni enviado. */
    Optional<IncomingEmail> read(Message message) {
        List<String> labels = message.getLabelIds() == null ? List.of() : message.getLabelIds();
        if (labels.contains(DRAFT)) return Optional.empty();

        MessagePart root = message.getPayload();
        Map<String, String> headers = headers(root);
        Address from = Address.parse(headers.get("from"));
        List<AttachmentRef> attachments = new ArrayList<>();
        collectAttachments(root, attachments);
        EmailContent content = new EmailContent(from.email(), from.name(), recipients(headers.get("to")), headers.get("subject"),
                body(root, "text/plain"), body(root, "text/html"), headers, attachments.stream().map(AttachmentRef::filename).toList());
        Instant receivedAt = message.getInternalDate() == null ? Instant.now() : Instant.ofEpochMilli(message.getInternalDate());
        return Optional.of(new IncomingEmail(message.getId(), message.getThreadId(), content, receivedAt, labels.contains(SENT), attachments));
    }

    /** Si una cabecera se repite, vale la primera. */
    private static Map<String, String> headers(MessagePart root) {
        Map<String, String> headers = new LinkedHashMap<>();
        if (root == null || root.getHeaders() == null) return headers;
        for (MessagePartHeader header : root.getHeaders()) headers.putIfAbsent(header.getName().toLowerCase(Locale.ROOT), header.getValue());
        return headers;
    }

    private static List<String> recipients(String header) {
        return header == null ? List.of() : Arrays.stream(header.split(",")).map(String::strip).toList();
    }

    /** La primera parte de ese tipo. */
    private static String body(MessagePart part, String mimeType) {
        if (part == null) return null;
        if (mimeType.equals(part.getMimeType()) && !isFile(part) && part.getBody() != null && part.getBody().getData() != null) {
            return new String(part.getBody().decodeData(), StandardCharsets.UTF_8);
        }
        return children(part).stream().map(child -> body(child, mimeType)).filter(Objects::nonNull).findFirst().orElse(null);
    }

    private static void collectAttachments(MessagePart part, List<AttachmentRef> found) {
        if (part == null) return;
        if (isFile(part) && part.getBody() != null && part.getBody().getAttachmentId() != null && !isInlineImage(part)) {
            String id = part.getBody().getAttachmentId();
            found.add(new AttachmentRef(part.getPartId() == null ? id : part.getPartId(), id, part.getFilename(), part.getMimeType()));
        }
        children(part).forEach(child -> collectAttachments(child, found));
    }

    private static boolean isFile(MessagePart part) {
        return part.getFilename() != null && !part.getFilename().isBlank();
    }

    /** Los logos y las firmas van dentro del texto: no son documentos. */
    private static boolean isInlineImage(MessagePart part) {
        return part.getMimeType() != null && part.getMimeType().startsWith("image/") && part.getHeaders() != null
                && part.getHeaders().stream().anyMatch(header -> "Content-ID".equalsIgnoreCase(header.getName()));
    }

    private static List<MessagePart> children(MessagePart part) {
        return part.getParts() == null ? List.of() : part.getParts();
    }

    /** "Nombre Apellido <correo@dominio>" o solo el correo. */
    private record Address(String email, String name) {

        static Address parse(String header) {
            if (header == null || header.isBlank()) return new Address(null, null);
            int start = header.indexOf('<');
            int end = header.indexOf('>');
            if (start < 0 || end < start) return new Address(header.strip(), null);
            String name = header.substring(0, start).strip().replaceAll("^\"|\"$", "");
            return new Address(header.substring(start + 1, end).strip(), name.isBlank() ? null : name);
        }
    }
}
