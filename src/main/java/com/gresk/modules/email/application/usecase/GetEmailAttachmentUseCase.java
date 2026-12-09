package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EmailAttachmentNotFoundException;
import com.gresk.modules.email.domain.exception.ForbiddenEmailOperationException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Un adjunto, comprobando que pertenece a la promotora. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEmailAttachmentUseCase {

    private final EmailAttachmentRepositoryPort repository;

    public EmailAttachment execute(UUID attachmentId, UUID promoterId) {
        EmailAttachmentId id = EmailAttachmentId.of(attachmentId);
        EmailAttachment attachment = repository.findById(id)
                .orElseThrow(() -> new EmailAttachmentNotFoundException(id));
        if (!attachment.isOwnedBy(PromoterId.of(promoterId))) {
            throw new ForbiddenEmailOperationException(
                    "Attachment " + attachmentId + " does not belong to promoter " + promoterId);
        }
        return attachment;
    }
}
