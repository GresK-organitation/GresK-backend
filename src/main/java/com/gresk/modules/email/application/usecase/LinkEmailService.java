package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.LinkEmailCommand;
import com.gresk.modules.email.application.port.in.LinkEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class LinkEmailService implements LinkEmailUseCase {

    private final OwnedEmails owned;
    private final EmailMessageRepository emails;
    private final EventApi events;
    private final ShowApi shows;

    @Override
    public EmailMessage link(LinkEmailCommand command) {
        EmailMessage email = owned.emailForUpdate(command.emailId(), command.promoterId());
        return assign(email, linkFor(command));
    }

    @Override
    public EmailMessage unlink(UUID emailId, UUID promoterId) {
        return assign(owned.emailForUpdate(emailId, promoterId), EmailLink.unassigned());
    }

    /** Un evento que cuelga de una producción lleva también a ella, y al revés. */
    private EmailLink linkFor(LinkEmailCommand command) {
        if (command.general()) return EmailLink.general();
        if (command.showId() != null) {
            ShowView show = shows.get(command.showId(), command.promoterId());
            return EmailLink.toShow(show.id(), show.eventId());
        }
        events.getOwned(command.eventId(), command.promoterId());
        return shows.findByEvent(command.eventId(), command.promoterId()).map(show -> EmailLink.toShow(show.id(), command.eventId()))
                .orElseGet(() -> EmailLink.toEvent(command.eventId()));
    }

    private EmailMessage assign(EmailMessage email, EmailLink link) {
        EmailLink previous = email.getLink();
        email.assignTo(link);
        EmailMessage saved = emails.save(email);
        if (saved.isInThread()) emails.relinkThread(saved, previous);
        return saved;
    }
}
