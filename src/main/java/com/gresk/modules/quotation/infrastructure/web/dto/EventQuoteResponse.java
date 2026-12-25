package com.gresk.modules.quotation.infrastructure.web.dto;

import com.gresk.modules.quotation.domain.model.QuoteStatus;
import com.gresk.modules.quotation.domain.model.valueobject.RiderType;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EventQuoteResponse(UUID id, UUID eventId, UUID promoterId, String currency, QuoteStatus status, List<Line> lines,
                                 BigDecimal totalEstimatedCost, Instant createdAt, Instant updatedAt) {

    @Schema(name = "QuoteLineResponse")
    public record Line(UUID id, RiderType riderType, UUID riderId, UUID lineItemId, RiderItemCategory category, String description, int quantity,
                       FulfillmentSource fulfillmentSource, UUID supplierId, UUID catalogItemId, BigDecimal unitCostAmount, String unitCostCurrency,
                       BigDecimal subtotal) {}
}
