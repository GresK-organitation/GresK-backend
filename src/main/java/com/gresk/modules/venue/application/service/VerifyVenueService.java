package com.gresk.modules.venue.application.service;

import com.gresk.modules.venue.application.port.in.VerifyVenueUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class VerifyVenueService implements VerifyVenueUseCase {

    private final VenueRepositoryPort venueRepository;

    @Override
    public Venue execute(String venueId, String adminId) {
        Venue venue = VenueLookup.findOrThrow(venueRepository, venueId);
        venue.verify(adminId);
        return venueRepository.save(venue);
    }
}
