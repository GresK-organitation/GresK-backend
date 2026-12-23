package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.RunViabilitySimulationCommand;
import com.gresk.modules.show.domain.model.valueobject.CostLineItem;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.RevenueAssumptions;
import com.gresk.shared.domain.valueobject.Percentage;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record RunViabilitySimulationRequest(
        @Size(max = 200) List<@Valid @NotNull CostLineItemRequest> costLineItems,
        @Schema(example = "20") @NotNull @Positive @DecimalMax("99999999.99") BigDecimal avgTicketPrice,
        @Schema(description = "Qué parte del aforo se espera vender", example = "80") @Min(0) @Max(100) int expectedSelloutPercent,
        @Schema(example = "EUR") @NotNull @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency) {

    public RunViabilitySimulationCommand toCommand(UUID showId, UUID promoterId) {
        List<CostLineItem> costs = costLineItems == null ? List.of() : costLineItems.stream().map(CostLineItemRequest::toDomain).toList();
        return new RunViabilitySimulationCommand(showId, promoterId, new FinancialSimulation(costs,
                new RevenueAssumptions(avgTicketPrice, Percentage.of(expectedSelloutPercent), currency)));
    }
}
