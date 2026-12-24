package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.email.api.EmailTextView;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.port.out.EmailDirectoryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class EmailDirectoryService implements EmailDirectoryApi {

    private final EmailDirectoryRepository emails;
    private final OwnedEmails ownedEmails;

    @Override
    public List<EmailSummaryView> findByShow(UUID showId, UUID eventId, UUID promoterId, int limit) {
        return emails.findByShow(showId, eventId, PromoterId.of(promoterId), limit);
    }

    @Override
    public List<EmailSummaryView> findUnassigned(UUID promoterId, int limit) {
        return emails.findUnassigned(PromoterId.of(promoterId), limit);
    }

    @Override
    public int countUnassigned(UUID promoterId) {
        return emails.countUnassigned(PromoterId.of(promoterId));
    }

    @Override
    public List<EmailSummaryView> search(UUID promoterId, String text, int limit) {
        return emails.search(PromoterId.of(promoterId), text, limit);
    }

    @Override
    public EmailTextView getText(UUID emailId, UUID promoterId) {
        EmailContent content = ownedEmails.email(emailId, promoterId).getContent();
        return new EmailTextView(content.subject(), content.bodyText(), content.fromName());
    }
}
