package com.gresk.modules.venue.application.service;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.application.port.in.RegisterVenueUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterVenueService implements RegisterVenueUseCase {

    private final VenueRepositoryPort venueRepository;

    @Override
    public Venue execute(RegisterVenueCommand command) {
        if (command.externalPlaceId() != null) {
            var existing = venueRepository.findByExternalPlaceId(command.externalPlaceId());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        Address address = new Address(command.street(), City.of(command.city()), command.country());
        Coordinates coordinates = (command.latitude() != null && command.longitude() != null)
                ? Coordinates.of(command.latitude(), command.longitude()) : null;
        Venue venue = command.requesterIsAdmin()
                ? Venue.registerVerified(command.requesterId(), command.name(), address, coordinates,
                        command.externalPlaceId())
                : Venue.propose(PromoterId.of(command.requesterId()), command.name(), address, coordinates,
                        command.externalPlaceId());
        return venueRepository.save(venue);
    }
}
