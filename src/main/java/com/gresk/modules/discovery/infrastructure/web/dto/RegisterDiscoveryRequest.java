package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDiscoveryRequest(@NotBlank String artistId, @NotNull DiscoverySource source) {}
