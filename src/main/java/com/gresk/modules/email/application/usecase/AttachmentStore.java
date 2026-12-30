package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ReceivedFile;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/** Guarda los ficheros de un correo. Llama al antivirus y al almacenamiento: fuera de una transacción. El mismo fichero dos veces se guarda una. */
@Slf4j
@Component
@RequiredArgsConstructor
class AttachmentStore {

    private final EmailAttachmentRepository attachments;
    private final FileStoragePort storage;
    private final AttachmentPolicy policy;
    private final AttachmentClassifier classifier;
    private final AttachmentScreening screening;

    /**
     * Uno que ha llegado. Si no se admite, solo queda constancia. Si el antivirus no contesta, falla sin guardar nada, para que se vuelva a
     * intentar.
     */
    void storeReceived(EmailMessage email, String partId, FileUpload upload) {
        ReceivedFile file = describe(partId, upload);
        if (attachments.exists(email.getId(), partId, file.sha256())) return;
        Optional<String> problem = screening.findProblem(file.filename(), upload.content());
        if (problem.isPresent()) {
            log.warn("Adjunto {} del correo {} bloqueado: {}", partId, email.getId(), problem.get());
            attachments.save(EmailAttachment.blocked(email, file, problem.get()));
            return;
        }
        store(email, file, upload.content(), false);
    }

    /** Uno que ha enviado la promotora: ya se revisó al adjuntarlo y no tiene que darlo por bueno. */
    void storeSent(EmailMessage email, String partId, FileUpload upload) {
        ReceivedFile file = describe(partId, upload);
        if (!attachments.exists(email.getId(), partId, file.sha256())) store(email, file, upload.content(), true);
    }

    private void store(EmailMessage email, ReceivedFile file, byte[] content, boolean accepted) {
        EmailAttachmentId id = EmailAttachmentId.generate();
        String key = policy.storageKey(email.getPromoterId().value(), email.getId().value(), id.value(), file.filename());
        storage.put(key, content, file.mimeType());
        try {
            EmailAttachment attachment = EmailAttachment.receive(id, email, file, key,
                    classifier.classify(file.filename(), email.getContent().subject()));
            if (accepted) attachment.accept(null);
            attachments.save(attachment);
        } catch (RuntimeException e) {
            storage.delete(key);
            throw e;
        }
    }

    private ReceivedFile describe(String partId, FileUpload upload) {
        return new ReceivedFile(partId, policy.sanitizeFilename(upload.filename()), policy.mimeType(upload.contentType()), upload.size(),
                sha256(upload.content()));
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("La JVM no tiene SHA-256", e);
        }
    }
}
