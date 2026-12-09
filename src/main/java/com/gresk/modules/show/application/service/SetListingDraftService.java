package com.gresk.modules.show.application.service;

import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.modules.show.application.port.in.SetListingDraftUseCase;
import com.gresk.modules.show.domain.exception.VenueCapacityExceededException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.MarketplaceListingPort;
import com.gresk.modules.show.domain.port.out.ShowRepositoryPort;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SetListingDraftService implements SetListingDraftUseCase {

    private final ShowRepositoryPort showRepository;
    private final MarketplaceListingPort marketplaceListingPort;

    @Override
    public Show execute(SetListingDraftCommand command) {
        Show show = ShowLookup.findOwned(showRepository, command.showId(), command.promoterId());
        VenueBooking venueBooking = show.getVenueBooking();

        if (venueBooking != null && command.totalCapacity() != null
                && command.totalCapacity() > venueBooking.confirmedCapacity()) {
            throw new VenueCapacityExceededException(command.totalCapacity(), venueBooking.confirmedCapacity());
        }

        String venueId = venueBooking != null ? venueBooking.venueId().toString() : null;

        Set<String> genres = command.genres() == null ? Set.of()
                : command.genres().stream().map(MusicGenre::name).collect(Collectors.toSet());

        UUID eventId = marketplaceListingPort.saveDraftListing(new MarketplaceListingPort.SaveDraftListingRequest(
                show.getId().value(),
                show.getLinkedMarketplaceEventId(),
                command.promoterId(),
                show.getName(),
                genres,
                show.getScheduledDate(),
                command.ticketPrice(),
                command.currency(),
                command.totalCapacity(),
                venueId,
                command.description(),
                command.coverImageFile(),
                command.artistIds()
        ));

        show.attachListingDraft(eventId);
        return showRepository.save(show);
    }
}
