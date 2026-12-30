package com.gresk.modules.show.infrastructure.web.mapper;

import com.gresk.modules.show.infrastructure.web.dto.ShowResponse.SettlementResponse;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.HoldWindow;
import com.gresk.modules.show.domain.model.valueobject.RevenueAssumptions;
import com.gresk.modules.show.domain.model.valueobject.SettlementSummary;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse.CostLineItemResponse;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse.FinancialSimulationResponse;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse.HoldWindowResponse;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse.VenueBookingResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ShowWebMapper {

    public ShowResponse toResponse(Show show) {
        return new ShowResponse(show.getId().value(), show.getPromoterId().value(), show.getName(), show.getScheduledDate(),
                show.getStatus(), toResponse(show.getVenueBooking()), toResponse(show.getHoldWindow()),
                toResponse(show.getFinancialSimulation()), toResponse(show.getSettlement()), show.getLinkedMarketplaceEventId(),
                show.getCancellationReason(), show.getCreatedAt(), show.getUpdatedAt());
    }

    private static VenueBookingResponse toResponse(VenueBooking venue) {
        return venue == null ? null : new VenueBookingResponse(venue.venueId().value(), venue.venueName(), venue.capacityConfigCode(),
                venue.capacityConfigLabel(), venue.confirmedCapacity(), venue.street(), venue.city(), venue.country(),
                venue.latitude(), venue.longitude());
    }

    private static HoldWindowResponse toResponse(HoldWindow hold) {
        return hold == null ? null : new HoldWindowResponse(hold.placedAt(), hold.expiresAt(), hold.isExpired(Instant.now()));
    }

    private static FinancialSimulationResponse toResponse(FinancialSimulation simulation) {
        if (simulation == null) return null;
        RevenueAssumptions revenue = simulation.revenueAssumptions();
        return new FinancialSimulationResponse(
                simulation.costLineItems().stream()
                        .map(item -> new CostLineItemResponse(item.category(), item.label(), item.amount(), item.nature())).toList(),
                revenue.avgTicketPrice(), revenue.expectedSelloutPercent().value(), revenue.currency());
    }

    private static SettlementResponse toResponse(SettlementSummary settlement) {
        return settlement == null ? null : new SettlementResponse(settlement.actualAttendance(), settlement.actualRevenue(),
                settlement.actualCosts(), settlement.netResult(), settlement.settledAt());
    }
}
