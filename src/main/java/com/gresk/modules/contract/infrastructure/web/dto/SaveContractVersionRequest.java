package com.gresk.modules.contract.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record SaveContractVersionRequest(
        @Schema(description = "Qué ha cambiado", example = "Sube el caché a 1.800 €") @Size(max = 1000) String changeSummary) {}
