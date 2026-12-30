package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RegisterDiscoveryRequest(@NotNull @Schema(example = "3f1c2b0a-5d8e-4a57-9c55-0d1f6f3f8a10") UUID artistId,
                                       @NotNull @Schema(description = "Qué ha hecho con el artista", example = "SAVE") DiscoverySource source) {}
