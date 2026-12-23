package com.gresk.modules.rider.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record LinkRiderRequest(@NotNull UUID riderId) {}
