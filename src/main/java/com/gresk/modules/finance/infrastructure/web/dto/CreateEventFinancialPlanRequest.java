package com.gresk.modules.finance.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record CreateEventFinancialPlanRequest(
        @Schema(description = "Desviación, en %, a partir de la que se avisa en una factura de proveedor. Sin indicar, 10", example = "10")
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal deviationThresholdPercentage) {}
