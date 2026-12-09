package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EventNotOwnedException;
import com.gresk.modules.email.domain.exception.InvalidLinkRequestException;
import com.gresk.modules.email.domain.exception.ShowNotOwnedException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Vincula un email a una producción (showId), a una ficha pública (eventId) o lo marca como
 * "general". Siempre dentro de los datos de la promotora. Vincular a un evento rellena también
 * la producción si ese evento ya cuelga de una, y viceversa.
 *
 * El vínculo se propaga al resto del hilo: los demás mensajes que estaban sin asignar, o que tenían
 * el mismo vínculo que este, pasan al nuevo. Los que la promotora ya asignó a otra producción se
 * respetan.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LinkEmailUseCase {

    private final EmailMessageRepositoryPort repository;
    private final GetEmailDetailUseCase      getEmailDetail;
    private final ShowEventLookupPort        lookup;

    public EmailMessage execute(UUID emailId, UUID promoterId, UUID eventId, UUID showId, boolean general) {
        int options = (eventId != null ? 1 : 0) + (showId != null ? 1 : 0) + (general ? 1 : 0);
        if (options != 1) throw new InvalidLinkRequestException();

        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        Link previous = Link.of(email);

        if (general) {
            email.markGeneral();
        } else if (showId != null) {
            var show = lookup.findShow(showId, promoterId).orElseThrow(() -> new ShowNotOwnedException(showId));
            email.linkToShow(show.showId(), show.linkedEventId());
        } else {
            if (!lookup.eventBelongsTo(eventId, promoterId)) throw new EventNotOwnedException(eventId);
            lookup.findShowByEvent(eventId, promoterId)
                    .ifPresentOrElse(s -> email.linkToShow(s.showId(), eventId), () -> email.linkToEvent(eventId));
        }
        EmailMessage saved = repository.save(email);
        propagateToThread(saved, previous);
        return saved;
    }

    /** Quita cualquier vínculo y devuelve el email (y los de su hilo con el mismo vínculo) a "Sin asignar". */
    public EmailMessage unlink(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        Link previous = Link.of(email);
        email.unlink();
        EmailMessage saved = repository.save(email);
        propagateToThread(saved, previous);
        return saved;
    }

    private void propagateToThread(EmailMessage source, Link previous) {
        if (source.getExternalThreadId() == null || source.getExternalThreadId().isBlank()) return;
        for (EmailMessage mate : repository.findByThread(source.getPromoterId(), source.getExternalThreadId())) {
            if (mate.getId().equals(source.getId())) continue;
            if (mate.getLinkStatus() != LinkStatus.UNASSIGNED && !Link.of(mate).equals(previous)) continue;

            switch (source.getLinkStatus()) {
                case GENERAL    -> mate.markGeneral();
                case UNASSIGNED -> mate.unlink();
                case LINKED     -> {
                    if (source.getShowId() != null) mate.linkToShow(source.getShowId(), source.getEventId());
                    else mate.linkToEvent(source.getEventId());
                }
            }
            repository.save(mate);
        }
    }

    private record Link(LinkStatus status, UUID showId, UUID eventId) {
        static Link of(EmailMessage m) {
            return new Link(m.getLinkStatus(), m.getShowId(), m.getEventId());
        }
    }
}
