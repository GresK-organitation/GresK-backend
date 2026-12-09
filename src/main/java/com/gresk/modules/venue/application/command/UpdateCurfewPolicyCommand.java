package com.gresk.modules.venue.application.command;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public record UpdateCurfewPolicyCommand(
        String venueId,
        LocalTime hardCutoff,
        Integer maxDecibels,
        Set<DayOfWeek> restrictedDays,
        String notes,
        String requesterId,
        boolean requesterIsAdmin
) {
}
