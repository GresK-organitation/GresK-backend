package com.gresk.modules.tastemaker.infrastructure.web.dto;

import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRecommendationRequest(@Schema(example = "EVENT") @NotNull RecommendationTargetType targetType, @NotNull UUID targetId,
                                          @Schema(example = "El directo del año") @Size(max = 1000) String note,
                                          boolean sponsored,
                                          @Schema(description = "Quién la patrocina; obligatorio si está patrocinada", example = "Cervezas Alba")
                                          @Size(max = 150) String sponsorName) {}
