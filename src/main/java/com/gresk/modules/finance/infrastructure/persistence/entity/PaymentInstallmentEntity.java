package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.domain.model.InstallmentPurpose;
import com.gresk.modules.finance.domain.model.InstallmentStatus;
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
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "payment_installments")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentInstallmentEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private InstallmentPurpose purpose;

    @Column(name = "linked_contract_id", nullable = false, updatable = false) private UUID contractId;
    @Column(name = "linked_settlement_id", updatable = false) private UUID settlementId;
    @Column(nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(nullable = false, updatable = false, length = 3) private String currency;
    @Column(updatable = false, length = 500) private String description;
    @Column(name = "due_date", nullable = false, updatable = false) private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InstallmentStatus status;

    @Column(name = "replaced_by_settlement_id") private UUID replacedBySettlementId;
    @Column(name = "paid_date") private LocalDate paidDate;
    @Column(name = "payment_method", length = 50) private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "wht_kind", length = 30)
    private WithholdingKind withholdingKind;

    @Column(name = "wht_rate_percentage", precision = 5, scale = 2) private BigDecimal withholdingRate;
    @Column(name = "wht_tax_base", precision = 12, scale = 2) private BigDecimal withholdingTaxBase;
    @Column(name = "wht_withheld_amount", precision = 12, scale = 2) private BigDecimal withheldAmount;
    @Column(name = "wht_exemption_reason") private String exemptionReason;

    @Version
    private Long version;

    public void update(PaymentInstallmentEntity changed) {
        status = changed.status;
        replacedBySettlementId = changed.replacedBySettlementId;
        paidDate = changed.paidDate;
        paymentMethod = changed.paymentMethod;
        withholdingKind = changed.withholdingKind;
        withholdingRate = changed.withholdingRate;
        withholdingTaxBase = changed.withholdingTaxBase;
        withheldAmount = changed.withheldAmount;
        exemptionReason = changed.exemptionReason;
    }
}
