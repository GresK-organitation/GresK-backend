package com.gresk.modules.venue.application.command;

import com.gresk.modules.venue.domain.model.VenueEditor;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record UpdateCurfewPolicyCommand(
        UUID venueId,
        LocalTime hardCutoff,
        Integer maxDecibels,
        Set<DayOfWeek> restrictedDays,
        String notes,
        VenueEditor editor
) {
}
