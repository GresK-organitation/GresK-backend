package com.gresk.modules.show.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.api.EventListingApi.EventListing;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.application.port.in.DuplicateShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DuplicateShowService implements DuplicateShowUseCase {

    private final OwnedShows ownedShows;
    private final ShowRepository shows;
    private final EventApi events;
    private final EventListingApi listings;

    @Override
    public Show execute(DuplicateShowCommand command) {
        Show source = ownedShows.find(command.showId(), command.promoterId());
        Show copy = Show.create(source.getPromoterId(), command.newName(), null);
        VenueBooking venue = source.getVenueBooking();
        if (venue != null) {
            copy.selectVenue(venue);
            if (source.getFinancialSimulation() != null) copy.simulate(source.getFinancialSimulation());
        }
        if (source.getLinkedMarketplaceEventId() != null) {
            events.find(source.getLinkedMarketplaceEventId()).filter(event -> event.promoterId().equals(command.promoterId()))
                    .ifPresent(event -> copy.attachListing(listings.create(listing(copy, event))));
        }
        return shows.save(copy);
    }

    /** Sin fecha ni portada. El recinto es el de la producción, aunque la ficha original tuviera otro. */
    private static EventListing listing(Show copy, EventView event) {
        VenueBooking venue = copy.getVenueBooking();
        return new EventListing(copy.getPromoterId().value(), copy.getName(), event.description(),
                event.genres().stream().map(MusicGenre::name).toList(), event.price(), event.currency(), event.totalCapacity(), null,
                venue != null ? venue.venueId().value() : null, event.artistIds(), null);
    }
}
