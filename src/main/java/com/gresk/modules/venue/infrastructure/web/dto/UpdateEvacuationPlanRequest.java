package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.UpdateEvacuationPlanCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateEvacuationPlanRequest(
        @NotBlank @Size(max = 512) String documentAssetId,
        @Min(1) int certifiedCapacity,
        @NotNull LocalDate lastReviewedAt,
        @Size(max = 255) String reviewedBy
) {
    public UpdateEvacuationPlanCommand toCommand(UUID venueId) {
        return new UpdateEvacuationPlanCommand(venueId, documentAssetId, certifiedCapacity, lastReviewedAt, reviewedBy);
    }
}
