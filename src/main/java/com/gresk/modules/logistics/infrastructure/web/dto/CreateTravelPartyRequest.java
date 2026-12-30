package com.gresk.modules.logistics.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateTravelPartyRequest(@NotNull UUID tourId) {}
