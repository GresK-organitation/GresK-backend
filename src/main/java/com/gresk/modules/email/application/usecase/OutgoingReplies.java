package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.domain.exception.AttachmentRejectedException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Las respuestas que salen de GresK, las escriba la promotora o las apruebe. Enviar y guardar son dos pasos: Gmail no puede deshacer el primero. */
@Slf4j
@Component
@RequiredArgsConstructor
class OutgoingReplies {

    static final int MAX_FILES = 10;
    /** Gmail rechaza a partir de unos 25 MB, contando lo que ocupa codificar los ficheros. */
    static final long MAX_TOTAL_BYTES = 20L * 1024 * 1024;

    private final PromoterMailbox mailbox;
    private final AttachmentScreening screening;
    private final AttachmentStore attachments;
    private final EmailMessageRepository emails;
    private final UserTurnPort turns;
    private final ApplicationEventPublisher events;
    private final TransactionOperations transaction;

    /** Comprueba la respuesta y la envía en el hilo del original. */
    PromoterMailbox.Sent send(EmailMessage original, String subject, String body, List<FileUpload> files) {
        if (body == null || body.isBlank()) throw new ValidationException("INVALID_EMAIL_REPLY", "El mensaje no puede estar vacío");
        requireAllowed(files);
        String to = original.replyRecipient()
                .orElseThrow(() -> new ValidationException("INVALID_EMAIL_REPLY", "No se encontró un destinatario al que responder"));
        EmailContent content = original.getContent();
        return mailbox.send(original.getPromoterId(), new OutgoingEmail(to, subject == null || subject.isBlank() ? content.replySubject() : subject.strip(),
                body, original.getExternalThreadId(), content.header("message-id"), content.header("references"), files));
    }

    /** Guarda lo enviado en la conversación, con el vínculo del original. */
    EmailMessage record(EmailMessage original, PromoterMailbox.Sent sent) {
        EmailMessage saved = transaction.execute(status -> {
            turns.take(IngestEmailService.TURN, UserId.of(original.getPromoterId().value()));
            // La sincronización puede haberlo traído ya
            return emails.findByExternalId(original.getPromoterId(), sent.result().externalMessageId()).orElseGet(() -> store(original, sent));
        });
        storeFiles(saved, sent.email().attachments());
        return saved;
    }

    private EmailMessage store(EmailMessage original, PromoterMailbox.Sent sent) {
        String header = sent.result().messageIdHeader();
        String threadId = sent.result().externalThreadId() != null ? sent.result().externalThreadId() : original.getExternalThreadId();
        EmailMessage outbound = EmailMessage.sent(original.getPromoterId(), sent.result().externalMessageId(), threadId,
                new EmailContent(sent.from(), null, List.of(sent.email().to()), sent.email().subject(), sent.email().body(), null,
                        header == null ? Map.of() : Map.of("message-id", header), List.of()), Instant.now());
        outbound.assignTo(original.getLink());
        EmailMessage saved = emails.save(outbound);
        if (saved.isInThread()) events.publishEvent(new ThreadActivityEvent(saved.getPromoterId().value(), saved.getExternalThreadId()));
        return saved;
    }

    /** El correo ya ha salido: si un fichero no se puede guardar, no se le dice a la promotora que ha fallado el envío. */
    private void storeFiles(EmailMessage saved, List<FileUpload> files) {
        for (int i = 0; i < files.size(); i++) {
            try {
                attachments.storeSent(saved, "out-" + i, files.get(i));
            } catch (RuntimeException e) {
                log.error("No se ha podido guardar el adjunto {} del correo enviado {}", i, saved.getId(), e);
            }
        }
    }

    private void requireAllowed(List<FileUpload> files) {
        if (files.size() > MAX_FILES) throw new AttachmentRejectedException("Se pueden adjuntar como máximo " + MAX_FILES + " archivos.");
        if (files.stream().mapToLong(FileUpload::size).sum() > MAX_TOTAL_BYTES) {
            throw new AttachmentRejectedException("Los adjuntos superan el máximo de 20 MB por mensaje.");
        }
        for (FileUpload file : files) {
            screening.findProblem(file.filename(), file.content()).ifPresent(problem -> {
                throw new AttachmentRejectedException("«" + file.filename() + "»: " + problem);
            });
        }
    }
}
