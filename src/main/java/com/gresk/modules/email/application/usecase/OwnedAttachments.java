package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EmailAttachmentNotFoundException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Los adjuntos de una promotora. Lo de otra es como si no existiera. */
@Component
@RequiredArgsConstructor
class OwnedAttachments {

    private final EmailAttachmentRepository attachments;

    EmailAttachment find(UUID attachmentId, UUID promoterId) {
        EmailAttachmentId id = new EmailAttachmentId(attachmentId);
        return attachments.findById(id).filter(attachment -> attachment.isOwnedBy(PromoterId.of(promoterId)))
                .orElseThrow(() -> new EmailAttachmentNotFoundException(id));
    }
}
