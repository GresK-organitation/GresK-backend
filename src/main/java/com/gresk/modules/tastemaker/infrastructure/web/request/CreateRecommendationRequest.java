package com.gresk.modules.tastemaker.infrastructure.web.request;

import jakarta.validation.constraints.NotBlank;

public record CreateRecommendationRequest(
        @NotBlank(message = "targetType must not be blank") String targetType,
        @NotBlank(message = "targetId must not be blank") String targetId,
        String note,
        boolean sponsored,
        String sponsorName
) {
}
