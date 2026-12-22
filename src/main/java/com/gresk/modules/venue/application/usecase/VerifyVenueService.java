package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.port.in.VerifyVenueUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VerifyVenueService implements VerifyVenueUseCase {

    private final VenueRepository venues;

    @Override
    public Venue execute(UUID venueId, UUID adminId) {
        Venue venue = VenueLookup.find(venues, venueId);
        venue.verify(adminId);
        return venues.save(venue);
    }
}
