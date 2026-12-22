package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.StoreAttachmentCommand;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Guarda un adjunto de email en el almacenamiento externo y registra sus metadatos.
 *
 * <ul>
 *   <li>{@link #execute}: adjunto recibido. Pasa la revisión de seguridad (formato, contenido real,
 *       antivirus); si no la pasa se registra como BLOCKED, sin fichero. Si el antivirus no responde
 *       la excepción se propaga y no se registra nada, así la siguiente sincronización lo reintenta.</li>
 *   <li>{@link #storeSent}: adjunto de una respuesta de la promotora, ya revisado al adjuntarlo; queda
 *       validado (ACCEPTED), porque lo ha enviado ella misma.</li>
 * </ul>
 * Idempotente por (email, parte MIME) y por contenido (sha256): re-sincronizar no duplica.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StoreEmailAttachmentUseCase {

    private final EmailMessageRepositoryPort    emailRepository;
    private final EmailAttachmentRepositoryPort attachmentRepository;
    private final FileStoragePort               storage;
    private final AttachmentPolicy              policy;
    private final AttachmentClassifier          classifier;
    private final AttachmentScreeningService    screening;

    public Optional<EmailAttachment> execute(StoreAttachmentCommand cmd) {
        return store(cmd, false);
    }

    public Optional<EmailAttachment> storeSent(StoreAttachmentCommand cmd) {
        return store(cmd, true);
    }

    private Optional<EmailAttachment> store(StoreAttachmentCommand cmd, boolean sentByPromoter) {
        EmailMessageId emailId = EmailMessageId.of(cmd.emailId());
        EmailMessage email = emailRepository.findById(emailId)
                .orElseThrow(() -> new EmailMessageNotFoundException(emailId));

        String filename = policy.sanitizeFilename(cmd.filename());
        String sha = sha256(cmd.content());
        if (attachmentRepository.existsByEmailIdAndPartId(emailId, cmd.partId())
                || attachmentRepository.existsByEmailIdAndSha256(emailId, sha)) {
            return Optional.empty();
        }

        EmailAttachmentId id = EmailAttachmentId.generate();
        String mime = cmd.mimeType() != null && !cmd.mimeType().isBlank() ? cmd.mimeType() : "application/octet-stream";

        if (!sentByPromoter) {
            AttachmentScreeningService.Verdict verdict = screening.screen(filename, cmd.content());
            if (!verdict.allowed()) {
                log.warn("Attachment {} of email {} blocked: {}", cmd.partId(), cmd.emailId(), verdict.reason());
                return Optional.of(attachmentRepository.save(EmailAttachment.blocked(
                        id, emailId, email.getPromoterId(), cmd.partId(), filename, mime,
                        cmd.content().length, sha, verdict.reason())));
            }
        }

        String key = policy.storageKey(email.getPromoterId().value(), cmd.emailId(), id.value(), filename);
        storage.put(key, cmd.content(), mime);
        try {
            EmailAttachment attachment = EmailAttachment.receive(
                    id, emailId, email.getPromoterId(), cmd.partId(), filename, mime,
                    cmd.content().length, sha, key, classifier.classify(filename, email.getSubject()));
            if (sentByPromoter) attachment.accept(null);
            return Optional.of(attachmentRepository.save(attachment));
        } catch (RuntimeException e) {
            storage.delete(key); // sin registro no debe quedar un objeto huérfano
            throw e;
        }
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
