package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.domain.model.CityDemandMilestone;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record CityDemandMilestoneResponse(UUID artistId, String artistName, String citySlug, String cityDisplayName,
                                          @Schema(description = "25, 50, 100 o 250") int votes, Instant reachedAt) {

    public static CityDemandMilestoneResponse from(CityDemandMilestone milestone) {
        return new CityDemandMilestoneResponse(milestone.artistId(), milestone.artistName(), milestone.citySlug(), milestone.cityDisplayName(),
                milestone.votes(), milestone.reachedAt());
    }
}
