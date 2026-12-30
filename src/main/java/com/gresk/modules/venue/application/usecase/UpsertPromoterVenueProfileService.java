package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.application.port.in.UpsertPromoterVenueProfileUseCase;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepository;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpsertPromoterVenueProfileService implements UpsertPromoterVenueProfileUseCase {

    private final PromoterVenueProfileRepository profiles;
    private final VenueRepository venues;

    @Override
    public PromoterVenueProfile execute(UpsertPromoterVenueProfileCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        VenueId venueId = new VenueId(command.venueId());
        if (!venues.existsById(venueId)) throw new VenueNotFoundException(venueId);

        PromoterVenueProfile profile = profiles.findByPromoterAndVenue(promoterId, venueId)
                .orElseGet(() -> PromoterVenueProfile.create(promoterId, venueId));
        profile.updateContact(command.contactName(), command.contactPhone(), command.contactEmail());
        profile.updateNotes(command.internalNotes());
        profile.replaceTags(command.tags());
        return profiles.save(profile);
    }
}
