package com.gresk.modules.event.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.PublishEventUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.api.PromoterApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PublishEventService implements PublishEventUseCase {

    private final EventRepository events;
    private final OwnedEvents ownedEvents;
    private final PromoterApi promoters;
    private final ArtistApi artists;
    private final EventLineups lineups;

    @Override
    public EventDetails execute(UUID eventId, UUID promoterId) {
        promoters.requireActive(promoterId);
        Event event = ownedEvents.findForUpdate(eventId, promoterId);
        event.publish();
        event.applyDiscountIfDue(Instant.now());
        Event published = events.save(event);
        artists.countEvent(published.getArtistIds());
        return lineups.of(published);
    }
}
