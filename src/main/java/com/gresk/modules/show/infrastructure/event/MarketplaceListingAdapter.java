package com.gresk.modules.show.infrastructure.event;

import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.application.usecase.CreateEventCommand;
import com.gresk.modules.event.application.usecase.CreateEventUseCase;
import com.gresk.modules.event.application.usecase.GetEventUseCase;
import com.gresk.modules.event.application.usecase.PublishEventUseCase;
import com.gresk.modules.event.application.usecase.UpdateEventCommand;
import com.gresk.modules.event.application.usecase.UpdateEventUseCase;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.show.domain.port.out.MarketplaceListingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador anti-corrupción hacia el módulo {@code event} (ver Javadoc de
 * {@link MarketplaceListingPort}). El {@code venueId} que llega aquí ya viene resuelto por
 * {@code SetListingDraftService} desde el {@code VenueBooking} del show -- este adaptador solo
 * traduce el request hacia el módulo {@code event}, que resuelve el resto de la ficha del recinto
 * contra el catálogo global.
 */
@Component
@RequiredArgsConstructor
public class MarketplaceListingAdapter implements MarketplaceListingPort {

    private final CreateEventUseCase  createEventUseCase;
    private final UpdateEventUseCase  updateEventUseCase;
    private final PublishEventUseCase publishEventUseCase;
    private final GetEventUseCase     getEventUseCase;

    @Override
    public UUID saveDraftListing(SaveDraftListingRequest r) {
        List<String> genres = List.copyOf(r.genres());
        List<String> artistIds = r.artistIds() != null ? r.artistIds() : List.of();

        if (r.existingMarketplaceEventId() == null) {
            CreateEventCommand command = new CreateEventCommand(
                    r.promoterId(), r.title(), genres, r.ticketPrice(), r.currency(), r.totalCapacity(),
                    r.eventDate(), null,
                    r.venueId(),
                    r.coverImageFile(), artistIds,
                    false, null, null,
                    r.description()
            );
            Event created = createEventUseCase.execute(command);
            return created.getId().value();
        }

        UpdateEventCommand command = new UpdateEventCommand(
                r.existingMarketplaceEventId().toString(), r.promoterId(),
                r.title(), r.description(), genres, r.ticketPrice(), r.currency(), r.totalCapacity(),
                r.eventDate(), r.venueId(),
                r.coverImageFile(), artistIds
        );
        Event updated = updateEventUseCase.execute(command);
        return updated.getId().value();
    }

    @Override
    public void publish(UUID marketplaceEventId, String promoterId) {
        publishEventUseCase.execute(marketplaceEventId.toString(), promoterId);
    }

    @Override
    public Optional<DraftListingSnapshot> findDraftListing(UUID marketplaceEventId, String promoterId) {
        Event event;
        try {
            event = getEventUseCase.execute(new GetEventQuery(marketplaceEventId.toString(), promoterId));
        } catch (EventNotFoundException e) {
            return Optional.empty();
        }

        VenueSnapshot venue = event.getVenueSnapshot();
        return Optional.of(new DraftListingSnapshot(
                event.getGenres().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()),
                event.getPrice() != null ? event.getPrice().amount()   : null,
                event.getPrice() != null ? event.getPrice().currency() : null,
                event.getCapacity() != null ? event.getCapacity().total() : null,
                venue != null ? venue.venueId().toString() : null,
                event.getDescription(),
                event.getArtistIds().stream().map(UUID::toString).toList()
        ));
    }
}
