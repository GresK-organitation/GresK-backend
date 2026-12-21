package com.gresk.modules.email.application.usecase;

import com.gresk.shared.domain.exception.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.application.command.StoreAttachmentCommand;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.email.domain.exception.AttachmentRejectedException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingAttachment;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.SentEmail;
import com.gresk.shared.domain.LinkStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Responde a un correo desde el Gmail de la promotora, dentro del mismo hilo, y guarda el mensaje
 * enviado (OUTBOUND) con el mismo vínculo que el original para que la conversación quede completa
 * en la producción. Lo usan tanto la respuesta manual como la aprobación de un borrador de IA.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReplyToEmailUseCase {

    private final EmailMessageRepositoryPort repository;
    private final GetEmailDetailUseCase      getEmailDetail;
    private final EmailSenderPort            sender;
    private final ObjectMapper               objectMapper;
    private final AttachmentScreeningService screening;
    private final StoreEmailAttachmentUseCase storeAttachment;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    /** Límites de lo que se adjunta a una respuesta (Gmail rechaza mensajes de más de ~25 MB). */
    public static final int  MAX_FILES       = 10;
    public static final long MAX_TOTAL_BYTES = 20L * 1024 * 1024;

    /** Fichero que la promotora adjunta a su respuesta. */
    public record ReplyFile(String filename, String mimeType, byte[] content) {}

    /** Respuesta manual: valida la pertenencia del correo y envía. */
    public EmailMessage execute(UUID emailId, UUID promoterId, String subject, String body) {
        return execute(emailId, promoterId, subject, body, List.of());
    }

    /** Respuesta manual con ficheros adjuntos (revisados antes de enviar). */
    public EmailMessage execute(UUID emailId, UUID promoterId, String subject, String body, List<ReplyFile> files) {
        return send(getEmailDetail.execute(emailId, promoterId), subject, body, files);
    }

    /** Envía {@code body} como respuesta a {@code original}. Un asunto vacío se calcula ("Re: …"). */
    public EmailMessage send(EmailMessage original, String subject, String body) {
        return send(original, subject, body, List.of());
    }

    public EmailMessage send(EmailMessage original, String subject, String body, List<ReplyFile> files) {
        if (body == null || body.isBlank()) {
            throw new ValidationException("INVALID_EMAIL_REPLY", "El mensaje no puede estar vacío");
        }
        List<ReplyFile> attachments = screenFiles(files);

        String to = recipientOf(original);
        if (to == null || to.isBlank() || "unknown".equals(to)) {
            throw new ValidationException("INVALID_EMAIL_REPLY", "No se encontró un destinatario al que responder");
        }
        String finalSubject = subject != null && !subject.isBlank() ? subject.strip() : replySubject(original);

        JsonNode headers = parseHeaders(original.getRawHeadersJson());
        SentEmail sent = sender.send(new OutgoingEmail(
                original.getPromoterId(), to, finalSubject, body,
                original.getExternalThreadId(),
                text(headers, "message-id"),
                text(headers, "references"),
                attachments.stream()
                        .map(f -> new OutgoingAttachment(f.filename(), f.mimeType(), f.content())).toList()));

        // Si la sincronización de Gmail ya trajo este mensaje, no se duplica
        if (repository.existsByExternalMessageId(sent.externalMessageId())) {
            return repository.findByExternalMessageId(sent.externalMessageId()).orElseThrow();
        }

        Map<String, String> sentHeaders = new LinkedHashMap<>();
        if (sent.messageIdHeader() != null) sentHeaders.put("message-id", sent.messageIdHeader());
        EmailMessage outbound = EmailMessage.sent(
                original.getPromoterId(),
                sent.externalMessageId(),
                sent.externalThreadId() != null ? sent.externalThreadId() : original.getExternalThreadId(),
                sent.fromAddress() != null ? sent.fromAddress() : "me",
                null,
                List.of(to), finalSubject, body, null, toJson(sentHeaders), Instant.now());
        inheritLink(original, outbound);
        EmailMessage saved = repository.save(outbound);
        if (saved.getExternalThreadId() != null && !saved.getExternalThreadId().isBlank()) {
            eventPublisher.publishEvent(new com.gresk.modules.email.application.event.ThreadActivityEvent(
                    saved.getPromoterId().value(), saved.getExternalThreadId()));
        }

        // Los ficheros enviados quedan en la ficha de la producción como documentos ya validados
        for (int i = 0; i < attachments.size(); i++) {
            ReplyFile f = attachments.get(i);
            storeAttachment.storeSent(new StoreAttachmentCommand(
                    saved.getId().value(), "out-" + i, f.filename(), f.mimeType(), f.content()));
        }
        return saved;
    }

    /** Valida número, tamaño total y seguridad de cada fichero; el primero que falle aborta el envío. */
    private List<ReplyFile> screenFiles(List<ReplyFile> files) {
        if (files == null || files.isEmpty()) return List.of();
        if (files.size() > MAX_FILES) {
            throw new AttachmentRejectedException("Se pueden adjuntar como máximo " + MAX_FILES + " archivos.");
        }
        long total = files.stream().mapToLong(f -> f.content().length).sum();
        if (total > MAX_TOTAL_BYTES) {
            throw new AttachmentRejectedException("Los adjuntos superan el máximo de 20 MB por mensaje.");
        }
        for (ReplyFile f : files) {
            AttachmentScreeningService.Verdict verdict = screening.screen(f.filename(), f.content());
            if (!verdict.allowed()) {
                throw new AttachmentRejectedException("«" + f.filename() + "»: " + verdict.reason());
            }
        }
        return files;
    }

    private static void inheritLink(EmailMessage from, EmailMessage to) {
        if (from.getLinkStatus() == LinkStatus.GENERAL) {
            to.markGeneral();
        } else if (from.getLinkStatus() == LinkStatus.LINKED) {
            if (from.getShowId() != null) to.linkToShow(from.getShowId(), from.getEventId());
            else if (from.getEventId() != null) to.linkToEvent(from.getEventId());
        }
    }

    /** A quien escribió el correo; si el original es uno nuestro, al primer destinatario. */
    private static String recipientOf(EmailMessage original) {
        if (original.isOutbound() && !original.getToAddresses().isEmpty()) {
            return original.getToAddresses().get(0);
        }
        return original.getFromAddress();
    }

    private static String replySubject(EmailMessage original) {
        String subject = original.getSubject() != null ? original.getSubject() : "";
        return subject.toLowerCase().startsWith("re:") ? subject : "Re: " + subject;
    }

    private JsonNode parseHeaders(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }

    private static String text(JsonNode node, String field) {
        return node != null && node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private String toJson(Map<String, String> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return null;
        }
    }
}
