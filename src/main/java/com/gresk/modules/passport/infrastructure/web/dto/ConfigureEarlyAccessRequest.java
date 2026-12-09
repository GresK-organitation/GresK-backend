package com.gresk.modules.passport.infrastructure.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfigureEarlyAccessRequest(@NotNull Boolean enabled, @NotBlank String minLevel, @Min(0) int quota) {}
