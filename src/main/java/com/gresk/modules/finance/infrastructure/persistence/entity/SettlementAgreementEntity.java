package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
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

/** Un acuerdo de liquidación. Lo pactado no cambia: solo se puede anular. */
@Entity
@Table(name = "settlement_agreements")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SettlementAgreementEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(name = "linked_event_id", nullable = false, updatable = false) private UUID eventId;
    @Column(name = "linked_contract_id", nullable = false, updatable = false) private UUID contractId;

    @Enumerated(EnumType.STRING)
    @Column(name = "deal_type", nullable = false, updatable = false, length = 30)
    private SettlementDealType dealType;

    @Column(name = "guaranteed_amount", updatable = false, precision = 12, scale = 2) private BigDecimal guaranteedAmount;
    @Column(name = "artist_percentage", updatable = false, precision = 5, scale = 2) private BigDecimal artistPercentage;
    @Column(name = "revenue_threshold", updatable = false, precision = 12, scale = 2) private BigDecimal revenueThreshold;
    @Enumerated(EnumType.STRING)
    @Column(name = "percentage_base", nullable = false, updatable = false, length = 30)
    private PercentageBase percentageBase;
    @Column(nullable = false, updatable = false, length = 3) private String currency;
    @Column(name = "contract_fee_snapshot", updatable = false, precision = 12, scale = 2) private BigDecimal contractFee;
    @Column(name = "artist_name_snapshot", updatable = false) private String artistName;
    @Column(name = "artist_tax_id_snapshot", updatable = false, length = 50) private String artistTaxId;
    @Column(name = "artist_country_snapshot", updatable = false, length = 2) private String artistCountry;
    @Column(name = "artist_tax_resident_snapshot", nullable = false, updatable = false) private boolean artistTaxResident;
    @Column(name = "snapshotted_at", nullable = false, updatable = false) private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettlementAgreementStatus status;

    @Version
    private Long version;

    public void update(SettlementAgreementEntity changed) {
        status = changed.status;
    }
}
