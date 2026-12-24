package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.model.valueobject.CostCategory;
import com.gresk.modules.show.domain.model.valueobject.CostNature;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Los bloques que aún no tiene la producción van a {@code null}. */
public record ShowResponse(
        UUID id,
        UUID promoterId,
        String name,
        Instant scheduledDate,
        ShowStatus status,
        VenueBookingResponse venueBooking,
        HoldWindowResponse holdWindow,
        FinancialSimulationResponse financialSimulation,
        SettlementResponse settlement,
        @Schema(description = "El evento que hace de ficha de venta") UUID linkedMarketplaceEventId,
        String cancellationReason,
        Instant createdAt,
        Instant updatedAt) {

    public record VenueBookingResponse(UUID venueId, String venueName, String capacityConfigCode, String capacityConfigLabel,
                                       int confirmedCapacity, String street, String city, String country, Double latitude,
                                       Double longitude) {}

    public record HoldWindowResponse(Instant placedAt, Instant expiresAt, boolean expired) {}

    public record CostLineItemResponse(CostCategory category, String label, BigDecimal amount, CostNature nature) {}

    public record FinancialSimulationResponse(List<CostLineItemResponse> costLineItems, BigDecimal avgTicketPrice,
                                              int expectedSelloutPercent, String currency) {}

    @Schema(name = "ShowSettlementResponse")
    public record SettlementResponse(int actualAttendance, BigDecimal actualRevenue, BigDecimal actualCosts, BigDecimal netResult,
                                     Instant settledAt) {}
}
