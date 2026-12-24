package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListEmailAttachmentsUseCase {

    private final EmailAttachmentRepository repository;
    private final GetEmailDetailUseCase         getEmailDetail;

    public List<EmailAttachment> execute(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        return repository.findByEmailId(email.getId());
    }
}
