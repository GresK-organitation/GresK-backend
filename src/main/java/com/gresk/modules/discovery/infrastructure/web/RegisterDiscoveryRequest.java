package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDiscoveryRequest(@NotBlank String artistId, @NotNull DiscoverySource source) {}
