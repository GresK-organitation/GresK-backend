package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ReviewEmailAttachmentUseCase;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ReviewEmailAttachmentService implements ReviewEmailAttachmentUseCase {

    private final OwnedAttachments ownedAttachments;
    private final OwnedEmails ownedEmails;
    private final EmailAttachmentRepository attachments;

    @Override
    public EmailAttachment accept(UUID attachmentId, UUID promoterId, AttachmentKind correctedKind) {
        EmailAttachment attachment = ownedAttachments.find(attachmentId, promoterId);
        if (ownedEmails.email(attachment.getEmailId().value(), promoterId).getLink().showId() == null) {
            throw new InvalidEmailStateException("Vincula el email a una producción antes de aceptar el documento.");
        }
        attachment.accept(correctedKind);
        return attachments.save(attachment);
    }

    @Override
    public EmailAttachment reject(UUID attachmentId, UUID promoterId) {
        EmailAttachment attachment = ownedAttachments.find(attachmentId, promoterId);
        attachment.reject();
        return attachments.save(attachment);
    }
}
