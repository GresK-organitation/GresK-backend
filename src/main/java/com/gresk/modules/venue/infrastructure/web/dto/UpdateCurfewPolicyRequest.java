package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.UpdateCurfewPolicyCommand;
import com.gresk.modules.venue.domain.model.VenueEditor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

/** Sin {@code restrictedDays}, la hora límite vale para todos los días. */
public record UpdateCurfewPolicyRequest(
        @NotNull LocalTime hardCutoff,
        @Positive Integer maxDecibels,
        Set<DayOfWeek> restrictedDays,
        @Size(max = 2000) String notes
) {
    public UpdateCurfewPolicyCommand toCommand(UUID venueId, VenueEditor editor) {
        return new UpdateCurfewPolicyCommand(venueId, hardCutoff, maxDecibels, restrictedDays, notes, editor);
    }
}
