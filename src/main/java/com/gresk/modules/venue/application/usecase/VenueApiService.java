package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueCapacityView;
import com.gresk.modules.venue.api.VenueView;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.CapacityConfiguration;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VenueApiService implements VenueApi {

    private final VenueRepository venues;

    @Override
    public Optional<VenueView> find(UUID venueId) {
        return venues.findById(new VenueId(venueId)).map(VenueApiService::toView);
    }

    @Override
    public VenueView get(UUID venueId) {
        return toView(VenueLookup.find(venues, venueId));
    }

    @Override
    public VenueCapacityView getCapacity(UUID venueId, String code) {
        CapacityConfiguration capacity = VenueLookup.find(venues, venueId).requireCapacityConfiguration(code);
        return new VenueCapacityView(capacity.code(), capacity.label(), capacity.maxCapacity());
    }

    private static VenueView toView(Venue venue) {
        Optional<Coordinates> coordinates = Optional.ofNullable(venue.getCoordinates());
        return new VenueView(venue.getId().value(), venue.getName(), venue.getAddress().street(), venue.getAddress().city().value(),
                venue.getAddress().country(), coordinates.map(Coordinates::latitude).orElse(null),
                coordinates.map(Coordinates::longitude).orElse(null), venue.isActive(), venue.isVerified());
    }
}
