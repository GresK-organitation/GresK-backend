package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.IngestEmailUseCase;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Trae mensajes de Gmail con sus ficheros. */
@Slf4j
@Component
@RequiredArgsConstructor
class GmailMessageImporter {

    private final GmailMailboxPort mailbox;
    private final IngestEmailUseCase ingest;
    private final EmailAttachmentRepository attachments;
    private final AttachmentStore store;

    /** Uno que falla no impide traer los demás, salvo que Google ya no deje leer. */
    Result importAll(PromoterId promoterId, GmailTokens tokens, List<String> messageIds) {
        int read = 0;
        int failed = 0;
        for (String messageId : messageIds) {
            try {
                if (importOne(promoterId, tokens, messageId)) read++;
            } catch (GmailNotConnectedException e) {
                throw e;
            } catch (DomainException e) {
                failed++;
                log.warn("No se ha podido traer el mensaje {} de Gmail: {}", messageId, e.getCode());
            } catch (RuntimeException e) {
                failed++;
                log.error("No se ha podido traer el mensaje {} de Gmail", messageId, e);
            }
        }
        return new Result(read, failed);
    }

    /** @return false si no era un correo que haya que guardar */
    private boolean importOne(PromoterId promoterId, GmailTokens tokens, String messageId) {
        Optional<IncomingEmail> incoming = mailbox.read(tokens, messageId);
        if (incoming.isEmpty()) return false;
        EmailMessage email = ingest.execute(promoterId, incoming.get());
        for (IncomingEmail.AttachmentRef file : incoming.get().attachments()) {
            if (attachments.exists(email.getId(), file.partId(), null)) continue;
            byte[] content = mailbox.download(tokens, messageId, file.attachmentId());
            store.storeReceived(email, file.partId(), new FileUpload(file.filename(), file.mimeType(), content));
        }
        return true;
    }

    record Result(int read, int failed) {}
}
