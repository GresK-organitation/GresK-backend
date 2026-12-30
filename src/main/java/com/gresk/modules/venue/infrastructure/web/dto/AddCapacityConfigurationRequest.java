package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.AddCapacityConfigurationCommand;
import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.model.valueobject.CapacityLayout;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddCapacityConfigurationRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 100) String label,
        @NotNull CapacityLayout layout,
        @Min(1) int maxCapacity
) {
    public AddCapacityConfigurationCommand toCommand(UUID venueId, VenueEditor editor) {
        return new AddCapacityConfigurationCommand(venueId, code, label, layout, maxCapacity, editor);
    }
}
