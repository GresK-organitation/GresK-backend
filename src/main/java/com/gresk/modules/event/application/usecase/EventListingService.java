package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.command.EventSheet;
import com.gresk.modules.event.application.command.UpdateEventCommand;
import com.gresk.modules.event.application.port.in.CancelEventUseCase;
import com.gresk.modules.event.application.port.in.CreateEventUseCase;
import com.gresk.modules.event.application.port.in.PublishEventUseCase;
import com.gresk.modules.event.application.port.in.UpdateEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventListingService implements EventListingApi {

    private final CreateEventUseCase createEvent;
    private final UpdateEventUseCase updateEvent;
    private final PublishEventUseCase publishEvent;
    private final CancelEventUseCase cancelEvent;

    @Override
    public UUID create(EventListing listing) {
        return createEvent.execute(new CreateEventCommand(listing.promoterId(), toSheet(listing), null, null)).event().getId().value();
    }

    @Override
    public void update(UUID eventId, EventListing listing) {
        updateEvent.execute(new UpdateEventCommand(eventId, listing.promoterId(), toSheet(listing)));
    }

    @Override
    public void publish(UUID eventId, UUID promoterId) {
        publishEvent.execute(eventId, promoterId);
    }

    @Override
    public void cancel(UUID eventId, UUID promoterId) {
        cancelEvent.execute(eventId, promoterId);
    }

    private static EventSheet toSheet(EventListing listing) {
        return new EventSheet(listing.title(), listing.description(), listing.genres(), listing.price(), listing.currency(),
                listing.totalCapacity(), listing.eventDate(), listing.venueId(), listing.artistIds(), listing.coverImage());
    }
}
