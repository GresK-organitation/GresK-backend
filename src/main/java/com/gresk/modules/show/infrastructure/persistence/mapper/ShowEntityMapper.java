package com.gresk.modules.show.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.valueobject.CostLineItem;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.HoldWindow;
import com.gresk.modules.show.domain.model.valueobject.RevenueAssumptions;
import com.gresk.modules.show.domain.model.valueobject.SettlementSummary;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.show.infrastructure.persistence.entity.ShowEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Percentage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ShowEntityMapper {

    private final JsonColumns json;

    public Show toDomain(ShowEntity e) {
        VenueBooking venue = e.getVenueId() == null ? null : new VenueBooking(new VenueId(e.getVenueId()), e.getVenueName(),
                e.getCapacityConfigCode(), e.getCapacityConfigLabel(), e.getConfirmedCapacity(), e.getVenueStreet(), e.getVenueCity(),
                e.getVenueCountry(), e.getVenueLatitude(), e.getVenueLongitude());
        HoldWindow hold = e.getHoldPlacedAt() == null ? null : new HoldWindow(e.getHoldPlacedAt(), e.getHoldExpiresAt());
        FinancialSimulation simulation = e.getAvgTicketPrice() == null ? null : new FinancialSimulation(
                json.readList(e.getCostLineItemsJson(), new TypeReference<>() {}),
                new RevenueAssumptions(e.getAvgTicketPrice(), Percentage.of(e.getExpectedSelloutPercent()), e.getSimulationCurrency()));
        SettlementSummary settlement = e.getSettlementSettledAt() == null ? null : new SettlementSummary(
                e.getSettlementActualAttendance(), e.getSettlementActualRevenue(), e.getSettlementActualCosts(),
                e.getSettlementNetResult(), e.getSettlementSettledAt());
        return Show.reconstitute(new ShowId(e.getId()), PromoterId.of(e.getPromoterId()), e.getCreatedAt(), e.getName(),
                e.getScheduledDate(), venue, hold, simulation, e.getStatus(), settlement, e.getLinkedMarketplaceEventId(),
                e.getCancellationReason(), e.getUpdatedAt());
    }

    /** Los costes del simulador con su total. Sin aforo o sin ocupación prevista, los que van por asistente suman cero. */
    public List<PlannedCostView> toPlannedCosts(ShowEntity e) {
        List<CostLineItem> costs = json.readList(e.getCostLineItemsJson(), new TypeReference<>() {});
        BigDecimal attendance = e.getConfirmedCapacity() == null || e.getExpectedSelloutPercent() == null ? BigDecimal.ZERO
                : BigDecimal.valueOf(e.getConfirmedCapacity()).multiply(Percentage.of(e.getExpectedSelloutPercent()).asFraction());
        return costs.stream().map(cost -> new PlannedCostView(cost.category().name(), cost.label(), cost.total(attendance))).toList();
    }

    public ShowEntity toEntity(Show show) {
        var entity = ShowEntity.builder()
                .id(show.getId().value())
                .promoterId(show.getPromoterId().value())
                .name(show.getName())
                .scheduledDate(show.getScheduledDate())
                .status(show.getStatus())
                .linkedMarketplaceEventId(show.getLinkedMarketplaceEventId())
                .cancellationReason(show.getCancellationReason())
                .createdAt(show.getCreatedAt())
                .updatedAt(show.getUpdatedAt());
        if (show.getVenueBooking() != null) {
            VenueBooking venue = show.getVenueBooking();
            entity.venueId(venue.venueId().value()).venueName(venue.venueName())
                    .capacityConfigCode(venue.capacityConfigCode()).capacityConfigLabel(venue.capacityConfigLabel())
                    .confirmedCapacity(venue.confirmedCapacity())
                    .venueStreet(venue.street()).venueCity(venue.city()).venueCountry(venue.country())
                    .venueLatitude(venue.latitude()).venueLongitude(venue.longitude());
        }
        if (show.getHoldWindow() != null) {
            entity.holdPlacedAt(show.getHoldWindow().placedAt()).holdExpiresAt(show.getHoldWindow().expiresAt());
        }
        if (show.getFinancialSimulation() != null) {
            RevenueAssumptions revenue = show.getFinancialSimulation().revenueAssumptions();
            entity.costLineItemsJson(json.write(show.getFinancialSimulation().costLineItems()))
                    .avgTicketPrice(revenue.avgTicketPrice())
                    .expectedSelloutPercent(revenue.expectedSelloutPercent().value())
                    .simulationCurrency(revenue.currency());
        }
        if (show.getSettlement() != null) {
            SettlementSummary settlement = show.getSettlement();
            entity.settlementActualAttendance(settlement.actualAttendance()).settlementActualRevenue(settlement.actualRevenue())
                    .settlementActualCosts(settlement.actualCosts()).settlementNetResult(settlement.netResult())
                    .settlementSettledAt(settlement.settledAt());
        }
        return entity.build();
    }
}
