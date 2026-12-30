package com.gresk.modules.passport.infrastructure.web.dto;

import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ConfigureEarlyAccessRequest(@NotNull Boolean enabled, @Schema(example = "GOLD") @NotNull LoyaltyLevel minLevel,
                                          @Schema(description = "Cuántas personas lo pueden canjear", example = "50") @Min(0) int quota) {}
