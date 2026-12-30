package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.application.port.in.RegisterVenueUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterVenueService implements RegisterVenueUseCase {

    private final VenueRepository venues;

    @Override
    public Venue execute(RegisterVenueCommand command) {
        return Optional.ofNullable(command.externalPlaceId()).flatMap(venues::findByExternalPlaceId)
                .orElseGet(() -> venues.save(newVenue(command)));
    }

    private static Venue newVenue(RegisterVenueCommand command) {
        Address address = new Address(command.street(), City.of(command.city()), command.country());
        Coordinates coordinates = command.latitude() == null || command.longitude() == null ? null
                : Coordinates.of(command.latitude(), command.longitude());
        return command.editor().admin()
                ? Venue.registerVerified(command.editor().id(), command.name(), address, coordinates, command.externalPlaceId())
                : Venue.propose(PromoterId.of(command.editor().id()), command.name(), address, coordinates, command.externalPlaceId());
    }
}
