package com.gresk.modules.tastemaker.infrastructure.web.dto;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record RecommendationResponse(UUID id, UUID tastemakerId, RecommendationTargetType targetType, UUID targetId, String note,
                                     boolean sponsored, String sponsorName, RecommendationStatus status,
                                     @Schema(description = "Lo calcula el servidor al publicar") boolean conflictOfInterest,
                                     Instant publishedAt) {}
