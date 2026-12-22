package com.gresk.modules.event.infrastructure.venue;

import com.gresk.modules.event.domain.port.out.VenueCatalogQueryPort;
import com.gresk.modules.venue.api.VenueApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VenueCatalogQueryAdapter implements VenueCatalogQueryPort {

    private final VenueApi venues;

    @Override
    public Optional<VenueSummary> findVenueSummary(UUID venueId) {
        return venues.find(venueId).map(v -> new VenueSummary(
                v.id(), v.name(), v.street(), v.city(), v.country(), v.latitude(), v.longitude()));
    }
}
