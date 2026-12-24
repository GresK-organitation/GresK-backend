package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.event.EmailReceivedEvent;
import com.gresk.modules.email.application.port.in.ReprocessEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ReprocessEmailService implements ReprocessEmailUseCase {

    private final OwnedEmails owned;
    private final EmailMessageRepository emails;
    private final ApplicationEventPublisher events;

    @Override
    public EmailMessage execute(UUID emailId, UUID promoterId) {
        EmailMessage email = owned.emailForUpdate(emailId, promoterId);
        email.retry();
        EmailMessage saved = emails.save(email);
        events.publishEvent(new EmailReceivedEvent(emailId));
        return saved;
    }
}
