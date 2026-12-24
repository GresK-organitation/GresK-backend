package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.application.command.LinkEmailCommand;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.exception.InvalidLinkRequestException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.show.api.ShowView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class LinkEmailServiceTest {

    private static final UUID PROMOTER = EmailFixtures.PROMOTER.value();
    private static final UUID SHOW = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();

    private final InMemoryEmail module = new InMemoryEmail();
    private final LinkEmailService service = new LinkEmailService(module.ownedEmails, module.emails, module.events, module.shows);
    private final EmailMessage email = module.emails.save(EmailFixtures.received("Alquiler", ""));
    private final EmailMessage sameThread = module.emails.save(EmailFixtures.received("Re: Alquiler", ""));
    private final EmailMessage assignedElsewhere = module.emails.save(EmailFixtures.received("Otra cosa", ""));

    @Test
    void laConversacionSigueAlCorreoSalvoLoQueYaEstabaEnOtroSitio() {
        assignedElsewhere.assignTo(EmailLink.toEvent(UUID.randomUUID()));
        EmailLink elsewhere = assignedElsewhere.getLink();
        when(module.shows.get(SHOW, PROMOTER)).thenReturn(new ShowView(SHOW, "Rock", EVENT));

        service.link(new LinkEmailCommand(email.getId().value(), PROMOTER, null, SHOW, false));

        assertThat(List.of(email, sameThread)).extracting(EmailMessage::getLink).containsOnly(EmailLink.toShow(SHOW, EVENT));
        assertThat(assignedElsewhere.getLink()).isEqualTo(elsewhere);
        service.unlink(sameThread.getId().value(), PROMOTER);
        assertThat(email.getLink().isUnassigned()).isTrue();
    }

    @Test
    void unEventoLlevaTambienASuProduccionSiLaTiene() {
        when(module.shows.findByEvent(EVENT, PROMOTER)).thenReturn(Optional.empty(), Optional.of(new ShowView(SHOW, "Rock", EVENT)));
        LinkEmailCommand toEvent = new LinkEmailCommand(email.getId().value(), PROMOTER, EVENT, null, false);

        assertThat(service.link(toEvent).getLink()).isEqualTo(EmailLink.toEvent(EVENT));
        assertThat(service.link(toEvent).getLink()).isEqualTo(EmailLink.toShow(SHOW, EVENT));
        assertThat(service.link(new LinkEmailCommand(email.getId().value(), PROMOTER, null, null, true)).getLink()).isEqualTo(EmailLink.general());
        assertThatThrownBy(() -> service.unlink(email.getId().value(), UUID.randomUUID())).isInstanceOf(EmailMessageNotFoundException.class);
    }

    @Test
    void hayQueIndicarExactamenteUnaOpcion() {
        assertThatThrownBy(() -> service.link(new LinkEmailCommand(email.getId().value(), PROMOTER, EVENT, SHOW, false))).isInstanceOf(InvalidLinkRequestException.class);
        assertThatThrownBy(() -> service.link(new LinkEmailCommand(email.getId().value(), PROMOTER, null, null, false))).isInstanceOf(InvalidLinkRequestException.class);
    }
}
