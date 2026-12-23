package com.gresk.modules.rider.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record DecideSubstitutionRequest(@NotNull Boolean approve) {}
