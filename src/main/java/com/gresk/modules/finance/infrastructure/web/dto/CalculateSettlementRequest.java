package com.gresk.modules.finance.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CalculateSettlementRequest(
        @Schema(description = "Lo que cobra quien vende las entradas, sin IVA. Sin indicar, la apuntada en los gastos", example = "300.00")
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal ticketingCommission) {}
