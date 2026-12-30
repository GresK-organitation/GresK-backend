package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.event.EmailReceivedEvent;
import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.application.port.in.IngestEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
class IngestEmailService implements IngestEmailUseCase {

    /** Quien guarda correo de una promotora espera a quien lo esté haciendo: así el mismo mensaje no entra dos veces. */
    static final String TURN = "email-ingest";

    private final EmailMessageRepository emails;
    private final UserTurnPort turns;
    private final ApplicationEventPublisher events;

    @Override
    public EmailMessage execute(PromoterId promoterId, IncomingEmail incoming) {
        turns.take(TURN, UserId.of(promoterId.value()));
        return emails.findByExternalId(promoterId, incoming.messageId()).orElseGet(() -> store(promoterId, incoming));
    }

    private EmailMessage store(PromoterId promoterId, IncomingEmail incoming) {
        if (incoming.sentByPromoter()) return storeSent(promoterId, incoming);
        EmailMessage saved = emails.save(EmailMessage.receive(promoterId, incoming.messageId(), incoming.threadId(), incoming.content(), incoming.receivedAt()));
        events.publishEvent(new EmailReceivedEvent(saved.getId().value()));
        return saved;
    }

    /** Lo que envía la promotora no se clasifica: sigue a su conversación, también si está marcada como general. */
    private EmailMessage storeSent(PromoterId promoterId, IncomingEmail incoming) {
        EmailMessage sent = EmailMessage.sent(promoterId, incoming.messageId(), incoming.threadId(), incoming.content(), incoming.receivedAt());
        if (sent.isInThread()) {
            emails.findThreadLink(promoterId, sent.getExternalThreadId(), Set.of(LinkStatus.LINKED, LinkStatus.GENERAL)).ifPresent(sent::assignTo);
        }
        EmailMessage saved = emails.save(sent);
        if (saved.isInThread()) events.publishEvent(new ThreadActivityEvent(promoterId.value(), saved.getExternalThreadId()));
        return saved;
    }
}
