package com.gresk.modules.venue.application.service;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.application.port.in.UpsertPromoterVenueProfileUseCase;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpsertPromoterVenueProfileService implements UpsertPromoterVenueProfileUseCase {

    private final PromoterVenueProfileRepositoryPort profileRepository;

    @Override
    public PromoterVenueProfile execute(UpsertPromoterVenueProfileCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        VenueId venueId = VenueId.of(command.venueId());

        PromoterVenueProfile profile = profileRepository.findByPromoterAndVenue(promoterId, venueId)
                .orElseGet(() -> PromoterVenueProfile.create(promoterId, venueId));

        profile.updateContact(command.contactName(), command.contactPhone(), command.contactEmail());
        profile.updateNotes(command.internalNotes());
        profile.replaceTags(command.tags());

        return profileRepository.save(profile);
    }
}
