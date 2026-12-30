package com.gresk.modules.venue.application.command;

import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.model.valueobject.CapacityLayout;

import java.util.UUID;

public record AddCapacityConfigurationCommand(
        UUID venueId,
        String code,
        String label,
        CapacityLayout layout,
        int maxCapacity,
        VenueEditor editor
) {
}
