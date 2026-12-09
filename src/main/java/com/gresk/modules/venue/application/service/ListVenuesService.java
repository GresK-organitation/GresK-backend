package com.gresk.modules.venue.application.service;

import com.gresk.modules.venue.application.port.in.ListVenuesUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListVenuesService implements ListVenuesUseCase {

    private final VenueRepositoryPort venueRepository;

    @Override
    public List<Venue> execute(String query, VerificationStatus status) {
        return venueRepository.search(query).stream()
                .filter(v -> status == null || v.getVerificationStatus() == status)
                .toList();
    }
}
