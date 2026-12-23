package com.gresk.modules.show.application.usecase;

import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.api.EventListingApi.EventListing;
import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.modules.show.application.port.in.SetListingDraftUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;
import java.util.UUID;

/** La portada se sube al final, fuera de la transacción: tarda y no debe retener una conexión a la base de datos. */
@Service
@RequiredArgsConstructor
public class SetListingDraftService implements SetListingDraftUseCase {

    private final OwnedShows ownedShows;
    private final ShowRepository shows;
    private final EventListingApi listings;
    private final TransactionOperations transaction;

    @Override
    public Show execute(SetListingDraftCommand command) {
        Show show = transaction.execute(status -> saveListing(command));
        if (command.coverImage() != null) {
            listings.update(show.getLinkedMarketplaceEventId(), onlyCover(command));
        }
        return show;
    }

    private Show saveListing(SetListingDraftCommand command) {
        Show show = ownedShows.find(command.showId(), command.promoterId());
        show.requireListingAllowed(command.totalCapacity());
        EventListing listing = listing(show, command);
        UUID eventId = show.getLinkedMarketplaceEventId();
        if (eventId == null) eventId = listings.create(listing);
        else listings.update(eventId, listing);
        show.attachListing(eventId);
        return shows.save(show);
    }

    private static EventListing listing(Show show, SetListingDraftCommand command) {
        VenueBooking venue = show.getVenueBooking();
        return new EventListing(command.promoterId(), show.getName(), command.description(),
                command.genres().stream().map(MusicGenre::name).toList(), command.ticketPrice(), command.currency(),
                command.totalCapacity(), show.getScheduledDate(), venue != null ? venue.venueId().value() : null,
                command.artistIds() != null ? command.artistIds() : List.of(), null);
    }

    private static EventListing onlyCover(SetListingDraftCommand command) {
        return new EventListing(command.promoterId(), null, null, null, null, null, null, null, null, null, command.coverImage());
    }
}
