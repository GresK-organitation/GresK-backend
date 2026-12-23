package com.gresk.modules.show.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PlaceHoldRequest(@Schema(description = "Hasta un año", example = "72") @Min(1) @Max(8784) int holdDurationHours) {}
