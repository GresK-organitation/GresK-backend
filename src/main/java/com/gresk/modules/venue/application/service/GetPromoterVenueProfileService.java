package com.gresk.modules.venue.application.service;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.application.port.in.GetPromoterVenueProfileUseCase;
import com.gresk.modules.venue.domain.exception.PromoterVenueProfileNotFoundException;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPromoterVenueProfileService implements GetPromoterVenueProfileUseCase {

    private final PromoterVenueProfileRepositoryPort profileRepository;

    @Override
    public PromoterVenueProfile execute(String promoterId, String venueId) {
        return profileRepository.findByPromoterAndVenue(PromoterId.of(promoterId), VenueId.of(venueId))
                .orElseThrow(() -> new PromoterVenueProfileNotFoundException(venueId));
    }
}
