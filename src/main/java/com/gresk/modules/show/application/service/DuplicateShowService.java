package com.gresk.modules.show.application.service;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.application.port.in.DuplicateShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.MarketplaceListingPort;
import com.gresk.modules.show.domain.port.out.ShowRepositoryPort;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class DuplicateShowService implements DuplicateShowUseCase {

    private final ShowRepositoryPort showRepository;
    private final MarketplaceListingPort marketplaceListingPort;

    @Override
    public Show execute(DuplicateShowCommand command) {
        Show source = ShowLookup.findOwned(showRepository, command.showId(), command.promoterId());

        Show clone = Show.create(PromoterId.of(command.promoterId()), command.newName(), null);

        VenueBooking venueBooking = source.getVenueBooking();
        if (venueBooking != null) {
            clone.selectVenue(venueBooking);
        }
        if (source.getFinancialSimulation() != null && venueBooking != null) {
            clone.runViabilitySimulation(source.getFinancialSimulation());
        }

        clone = showRepository.save(clone);

        if (source.getLinkedMarketplaceEventId() != null) {
            Optional<MarketplaceListingPort.DraftListingSnapshot> draft =
                    marketplaceListingPort.findDraftListing(source.getLinkedMarketplaceEventId());
            if (draft.isPresent()) {
                MarketplaceListingPort.DraftListingSnapshot d = draft.get();
                Set<String> genres = d.genres() != null ? d.genres()
                        : java.util.Set.<String>of();
                // Validar que los nombres de género siguen siendo válidos antes de reenviarlos.
                genres.forEach(MusicGenre::valueOf);

                // El recinto del clon es el de su propio VenueBooking (ya asignado arriba), no el
                // del listado original -- por si el clon se confirma en un recinto distinto.
                String venueId = venueBooking != null ? venueBooking.venueId().toString() : null;

                var eventId = marketplaceListingPort.saveDraftListing(new MarketplaceListingPort.SaveDraftListingRequest(
                        clone.getId().value(),
                        null,
                        command.promoterId(),
                        clone.getName(),
                        genres,
                        null,
                        d.ticketPrice(),
                        d.currency(),
                        d.totalCapacity(),
                        venueId,
                        d.description(),
                        null,
                        d.artistIds()
                ));
                clone.attachListingDraft(eventId);
                clone = showRepository.save(clone);
            }
        }

        return clone;
    }
}
