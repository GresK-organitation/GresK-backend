package com.gresk.modules.quotation.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record GenerateEventQuoteRequest(
        @Schema(example = "EUR") @NotNull @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency) {}
