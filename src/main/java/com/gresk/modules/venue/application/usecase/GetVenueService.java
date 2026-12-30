package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.port.in.GetVenueUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetVenueService implements GetVenueUseCase {

    private final VenueRepository venues;

    @Override
    public Venue execute(UUID venueId) {
        return VenueLookup.find(venues, venueId);
    }
}
