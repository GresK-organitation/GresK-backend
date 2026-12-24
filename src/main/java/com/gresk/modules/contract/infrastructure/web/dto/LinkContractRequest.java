package com.gresk.modules.contract.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/** Una de las dos cosas, y solo una. */
public record LinkContractRequest(UUID showId, @Schema(description = "No es de ninguna producción") Boolean general) {}
