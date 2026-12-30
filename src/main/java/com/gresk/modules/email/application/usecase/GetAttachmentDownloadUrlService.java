package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.EmailAttachmentApi;
import com.gresk.modules.email.application.port.in.GetAttachmentDownloadUrlUseCase;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class GetAttachmentDownloadUrlService implements GetAttachmentDownloadUrlUseCase, EmailAttachmentApi {

    private static final Duration TTL = Duration.ofMinutes(5);

    private final OwnedAttachments owned;
    private final EmailAttachmentRepository attachments;
    private final FileStoragePort storage;

    @Override
    public FileStoragePort.SignedUrl execute(UUID attachmentId, UUID promoterId) {
        EmailAttachment attachment = owned.find(attachmentId, promoterId);
        attachment.requireNotBlocked();
        return storage.signedDownloadUrl(attachment.getStorageKey(), attachment.getFilename(), TTL);
    }

    @Override
    public String downloadUrl(UUID attachmentId, UUID promoterId) {
        return execute(attachmentId, promoterId).url();
    }

    @Override
    public Optional<String> findNameInShow(UUID attachmentId, UUID showId, UUID promoterId) {
        return attachments.findNameInShow(new EmailAttachmentId(attachmentId), showId, PromoterId.of(promoterId));
    }
}
