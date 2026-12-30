package com.gresk.modules.finance.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RectifyInvoiceRequest(
        @Schema(description = "Sale en la factura rectificativa", example = "Patrocinio cancelado") @NotBlank @Size(max = 500) String reason) {}
