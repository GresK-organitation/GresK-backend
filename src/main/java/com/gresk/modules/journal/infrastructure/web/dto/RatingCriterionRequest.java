package com.gresk.modules.journal.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingCriterionRequest(@Schema(example = "Luces") @NotBlank @Size(max = 60) String label, @NotNull @Min(1) @Max(5) Integer value) {}
