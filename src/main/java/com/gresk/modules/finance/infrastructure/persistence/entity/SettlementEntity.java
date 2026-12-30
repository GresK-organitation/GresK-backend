package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "settlements")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SettlementEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(name = "linked_event_id", nullable = false, updatable = false) private UUID eventId;
    @Column(name = "settlement_agreement_id", nullable = false, updatable = false) private UUID agreementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "deal_type", nullable = false, updatable = false, length = 30)
    private SettlementDealType dealType;

    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "gross_box_office", nullable = false, precision = 12, scale = 2) private BigDecimal grossBoxOffice;
    @Column(name = "ticket_vat_rate", nullable = false, precision = 5, scale = 2) private BigDecimal ticketVatRate;
    @Column(name = "vat_deducted", nullable = false, precision = 12, scale = 2) private BigDecimal vatDeducted;
    @Column(name = "net_box_office", nullable = false, precision = 12, scale = 2) private BigDecimal netBoxOffice;
    @Column(name = "ticketing_commission_deducted", nullable = false, precision = 12, scale = 2) private BigDecimal ticketingCommissionDeducted;
    @Column(name = "guaranteed_component", precision = 12, scale = 2) private BigDecimal guaranteedComponent;
    @Column(name = "percentage_component", precision = 12, scale = 2) private BigDecimal percentageComponent;
    @Column(name = "artist_payable_amount", nullable = false, precision = 14, scale = 2) private BigDecimal artistPayable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettlementStatus status;

    @Column(name = "calculated_at", nullable = false) private Instant calculatedAt;
    @Column(name = "approved_at") private Instant approvedAt;

    @Version
    private Long version;

    public void update(SettlementEntity changed) {
        currency = changed.currency;
        grossBoxOffice = changed.grossBoxOffice;
        ticketVatRate = changed.ticketVatRate;
        vatDeducted = changed.vatDeducted;
        netBoxOffice = changed.netBoxOffice;
        ticketingCommissionDeducted = changed.ticketingCommissionDeducted;
        guaranteedComponent = changed.guaranteedComponent;
        percentageComponent = changed.percentageComponent;
        artistPayable = changed.artistPayable;
        status = changed.status;
        calculatedAt = changed.calculatedAt;
        approvedAt = changed.approvedAt;
    }
}
