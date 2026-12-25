package com.gresk.modules.show.infrastructure.persistence.entity;

import com.gresk.modules.show.domain.model.ShowStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shows")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShowEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false)
    private UUID promoterId;

    @Column(nullable = false) private String name;
    @Column(name = "scheduled_date") private Instant scheduledDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShowStatus status;

    // El recinto, tal como estaba al elegirlo
    @Column(name = "venue_id") private UUID venueId;
    @Column(name = "venue_name") private String venueName;
    @Column(name = "capacity_config_code", length = 50) private String capacityConfigCode;
    @Column(name = "capacity_config_label") private String capacityConfigLabel;
    @Column(name = "confirmed_capacity") private Integer confirmedCapacity;
    @Column(name = "venue_street") private String venueStreet;
    @Column(name = "venue_city", length = 100) private String venueCity;
    @Column(name = "venue_country", length = 100) private String venueCountry;
    @Column(name = "venue_latitude") private Double venueLatitude;
    @Column(name = "venue_longitude") private Double venueLongitude;

    @Column(name = "hold_placed_at") private Instant holdPlacedAt;
    @Column(name = "hold_expires_at") private Instant holdExpiresAt;

    @Column(name = "cost_line_items", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String costLineItemsJson;
    @Column(name = "avg_ticket_price", precision = 10, scale = 2) private BigDecimal avgTicketPrice;
    @Column(name = "expected_sellout_percent") private Integer expectedSelloutPercent;
    @Column(name = "simulation_currency", length = 10) private String simulationCurrency;

    @Column(name = "settlement_actual_attendance") private Integer settlementActualAttendance;
    @Column(name = "settlement_actual_revenue", precision = 12, scale = 2) private BigDecimal settlementActualRevenue;
    @Column(name = "settlement_actual_costs", precision = 12, scale = 2) private BigDecimal settlementActualCosts;
    @Column(name = "settlement_net_result", precision = 12, scale = 2) private BigDecimal settlementNetResult;
    @Column(name = "settlement_settled_at") private Instant settlementSettledAt;

    @Column(name = "linked_marketplace_event_id") private UUID linkedMarketplaceEventId;
    @Column(name = "cancellation_reason", columnDefinition = "TEXT") private String cancellationReason;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    @Version
    private Long version;

    /** Copia todo menos la promotora y la fecha de creación, que no cambian. */
    public void update(ShowEntity changed) {
        name = changed.name;
        scheduledDate = changed.scheduledDate;
        status = changed.status;
        venueId = changed.venueId;
        venueName = changed.venueName;
        capacityConfigCode = changed.capacityConfigCode;
        capacityConfigLabel = changed.capacityConfigLabel;
        confirmedCapacity = changed.confirmedCapacity;
        venueStreet = changed.venueStreet;
        venueCity = changed.venueCity;
        venueCountry = changed.venueCountry;
        venueLatitude = changed.venueLatitude;
        venueLongitude = changed.venueLongitude;
        holdPlacedAt = changed.holdPlacedAt;
        holdExpiresAt = changed.holdExpiresAt;
        costLineItemsJson = changed.costLineItemsJson;
        avgTicketPrice = changed.avgTicketPrice;
        expectedSelloutPercent = changed.expectedSelloutPercent;
        simulationCurrency = changed.simulationCurrency;
        settlementActualAttendance = changed.settlementActualAttendance;
        settlementActualRevenue = changed.settlementActualRevenue;
        settlementActualCosts = changed.settlementActualCosts;
        settlementNetResult = changed.settlementNetResult;
        settlementSettledAt = changed.settlementSettledAt;
        linkedMarketplaceEventId = changed.linkedMarketplaceEventId;
        cancellationReason = changed.cancellationReason;
        updatedAt = changed.updatedAt;
    }
}
