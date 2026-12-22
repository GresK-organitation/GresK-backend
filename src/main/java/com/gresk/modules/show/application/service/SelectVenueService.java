package com.gresk.modules.show.application.service;

import com.gresk.modules.show.application.command.SelectVenueCommand;
import com.gresk.modules.show.application.port.in.SelectVenueUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.domain.port.out.ShowRepositoryPort;
import com.gresk.modules.show.domain.port.out.VenueTechnicalFileQueryPort;
import com.gresk.modules.show.domain.port.out.VenueTechnicalFileQueryPort.VenueCapacity;
import com.gresk.modules.show.domain.port.out.VenueTechnicalFileQueryPort.VenueSummary;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SelectVenueService implements SelectVenueUseCase {

    private final ShowRepositoryPort showRepository;
    private final VenueTechnicalFileQueryPort venueTechnicalFile;

    @Override
    public Show execute(SelectVenueCommand command) {
        Show show = ShowLookup.findOwned(showRepository, command.showId(), command.promoterId());

        VenueId venueId = VenueId.of(command.venueId());
        VenueSummary venue = venueTechnicalFile.getVenue(venueId.value());
        VenueCapacity capacity = venueTechnicalFile.getCapacity(venueId.value(), command.capacityConfigCode());

        show.selectVenue(new VenueBooking(venueId, venue.name(), capacity.code(), capacity.label(), capacity.maxCapacity(),
                venue.street(), venue.city(), venue.country(), venue.latitude(), venue.longitude()));
        return showRepository.save(show);
    }
}
