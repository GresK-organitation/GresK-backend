package com.gresk.modules.venue.application.command;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateEvacuationPlanCommand(
        UUID venueId,
        String documentAssetId,
        int certifiedCapacity,
        LocalDate lastReviewedAt,
        String reviewedBy
) {
}
