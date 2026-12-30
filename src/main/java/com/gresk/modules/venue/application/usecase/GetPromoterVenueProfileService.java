package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.port.in.GetPromoterVenueProfileUseCase;
import com.gresk.modules.venue.domain.exception.PromoterVenueProfileNotFoundException;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPromoterVenueProfileService implements GetPromoterVenueProfileUseCase {

    private final PromoterVenueProfileRepository profiles;

    @Override
    public PromoterVenueProfile execute(UUID promoterId, UUID venueId) {
        VenueId venue = new VenueId(venueId);
        return profiles.findByPromoterAndVenue(PromoterId.of(promoterId), venue)
                .orElseThrow(() -> new PromoterVenueProfileNotFoundException(venue));
    }
}
