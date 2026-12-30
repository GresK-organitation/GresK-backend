package com.gresk.modules.quotation.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SupplierUsageSummaryResponse(UUID supplierId, int eventsCount, @Schema(description = "Un importe por moneda") List<Total> totals,
                                           Instant lastUsedAt, String lastEventTitle) {

    @Schema(name = "SupplierUsageTotalResponse")
    public record Total(BigDecimal amount, String currency) {}
}
