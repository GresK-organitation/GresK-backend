package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.UpdateLoadingDockSpecCommand;
import com.gresk.modules.venue.domain.model.VenueEditor;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.UUID;

public record UpdateLoadingDockSpecRequest(
        @Positive @DecimalMax("9999.99") double accessHeightMeters,
        @Positive @DecimalMax("9999.99") double accessWidthMeters,
        @Positive @DecimalMax("99999999.99") double maxVehicleWeightKg,
        @NotNull LocalTime windowStart,
        @NotNull LocalTime windowEnd,
        @Min(1) int dockCount,
        @Size(max = 2000) String notes
) {
    public UpdateLoadingDockSpecCommand toCommand(UUID venueId, VenueEditor editor) {
        return new UpdateLoadingDockSpecCommand(venueId, accessHeightMeters, accessWidthMeters, maxVehicleWeightKg,
                windowStart, windowEnd, dockCount, notes, editor);
    }
}
