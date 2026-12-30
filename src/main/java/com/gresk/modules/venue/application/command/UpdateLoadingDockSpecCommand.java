package com.gresk.modules.venue.application.command;

import com.gresk.modules.venue.domain.model.VenueEditor;

import java.time.LocalTime;
import java.util.UUID;

public record UpdateLoadingDockSpecCommand(
        UUID venueId,
        double accessHeightMeters,
        double accessWidthMeters,
        double maxVehicleWeightKg,
        LocalTime windowStart,
        LocalTime windowEnd,
        int dockCount,
        String notes,
        VenueEditor editor
) {
}
