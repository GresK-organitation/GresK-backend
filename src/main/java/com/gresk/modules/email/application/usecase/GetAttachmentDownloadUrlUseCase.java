package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/** URL firmada y de vida corta para descargar un adjunto directamente del almacenamiento. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAttachmentDownloadUrlUseCase {

    static final Duration TTL = Duration.ofMinutes(5);

    private final GetEmailAttachmentUseCase getAttachment;
    private final FileStoragePort           storage;

    public FileStoragePort.SignedUrl execute(UUID attachmentId, UUID promoterId) {
        EmailAttachment attachment = getAttachment.execute(attachmentId, promoterId);
        if (attachment.isBlocked()) {
            throw new com.gresk.modules.email.domain.exception.InvalidEmailStateException(
                    "El adjunto está bloqueado por seguridad: " + attachment.getBlockReason());
        }
        return storage.signedDownloadUrl(attachment.getStorageKey(), attachment.getFilename(), TTL);
    }
}
