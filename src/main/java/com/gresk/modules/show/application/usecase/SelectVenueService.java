package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.SelectVenueCommand;
import com.gresk.modules.show.application.port.in.SelectVenueUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueCapacityView;
import com.gresk.modules.venue.api.VenueView;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SelectVenueService implements SelectVenueUseCase {

    private final OwnedShows ownedShows;
    private final ShowRepository shows;
    private final VenueApi venues;

    @Override
    public Show execute(SelectVenueCommand command) {
        Show show = ownedShows.find(command.showId(), command.promoterId());
        VenueView venue = venues.get(command.venueId());
        VenueCapacityView capacity = venues.getCapacity(command.venueId(), command.capacityConfigCode());
        show.selectVenue(new VenueBooking(new VenueId(venue.id()), venue.name(), capacity.code(), capacity.label(),
                capacity.maxCapacity(), venue.street(), venue.city(), venue.country(), venue.latitude(), venue.longitude()));
        return shows.save(show);
    }
}
