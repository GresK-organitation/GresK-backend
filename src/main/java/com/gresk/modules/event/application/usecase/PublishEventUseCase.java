package com.gresk.modules.event.application.usecase;

import com.gresk.modules.artist.domain.model.Artist;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.ForbiddenOperationException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.exception.PromoterNotActiveException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.port.out.AccountStatusPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublishEventUseCase {

    private final EventRepository      eventRepository;
    private final ArtistRepositoryPort artistRepository;
    private final AccountStatusPort    accountStatusPort;

    @Transactional
    public Event execute(String eventId, String requesterId) {
        UUID accountId = UUID.fromString(requesterId);
        if (accountStatusPort.getStatus(accountId) != AccountStatus.ACTIVE) {
            throw new PromoterNotActiveException("Promoter account is not active: " + accountId);
        }

        EventId id = EventId.of(eventId);
        PromoterId requester = PromoterId.of(requesterId);

        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        if (!event.getPromoterId().equals(requester)) {
            throw new ForbiddenOperationException(
                    "Promoter " + requesterId + " is not the owner of event " + eventId);
        }

        event.publish();
        event.applyDiscountIfDue(Instant.now()); // descuento preparado antes de abrir la venta
        Event saved = eventRepository.save(event);

        // Incrementar eventsPlayed en cada Artist del cartel
        saved.getArtistIds().forEach(artistId ->
                artistRepository.findById(ArtistId.of(artistId.toString()))
                        .ifPresent(artist -> {
                            artist.incrementEventsPlayed();
                            artistRepository.save(artist);
                        }));

        return saved;
    }
}
