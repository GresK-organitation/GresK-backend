package com.gresk.modules.show.infrastructure.venue;

import com.gresk.modules.show.domain.port.out.VenueTechnicalFileQueryPort;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueCapacityView;
import com.gresk.modules.venue.api.VenueView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VenueTechnicalFileQueryAdapter implements VenueTechnicalFileQueryPort {

    private final VenueApi venues;

    @Override
    public VenueSummary getVenue(UUID venueId) {
        VenueView venue = venues.get(venueId);
        return new VenueSummary(venue.id(), venue.name(), venue.street(), venue.city(), venue.country(), venue.latitude(), venue.longitude());
    }

    @Override
    public VenueCapacity getCapacity(UUID venueId, String capacityConfigCode) {
        VenueCapacityView capacity = venues.getCapacity(venueId, capacityConfigCode);
        return new VenueCapacity(capacity.code(), capacity.label(), capacity.maxCapacity());
    }

    @Override
    public boolean isVerified(UUID venueId) {
        return venues.find(venueId).filter(VenueView::verified).isPresent();
    }
}
