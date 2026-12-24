package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListEmailAttachmentsUseCase;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ListEmailAttachmentsService implements ListEmailAttachmentsUseCase {

    private final OwnedEmails owned;
    private final EmailAttachmentRepository attachments;

    @Override
    public List<EmailAttachment> execute(UUID emailId, UUID promoterId) {
        return attachments.findByEmail(owned.email(emailId, promoterId).getId());
    }
}
