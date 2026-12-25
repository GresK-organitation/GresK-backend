package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.command.UpdateLoadingDockSpecCommand;
import com.gresk.modules.venue.application.port.in.UpdateLoadingDockSpecUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.LoadingDockSpec;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateLoadingDockSpecService implements UpdateLoadingDockSpecUseCase {

    private final VenueRepository venues;

    @Override
    public Venue execute(UpdateLoadingDockSpecCommand command) {
        Venue venue = VenueLookup.findEditable(venues, command.venueId(), command.editor());
        venue.updateLoadingDockSpec(new LoadingDockSpec(command.accessHeightMeters(), command.accessWidthMeters(),
                command.maxVehicleWeightKg(), command.windowStart(), command.windowEnd(), command.dockCount(), command.notes()));
        return venues.save(venue);
    }
}
