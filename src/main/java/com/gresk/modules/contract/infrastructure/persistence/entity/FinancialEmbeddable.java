package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTaxType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.List;

@Embeddable
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FinancialEmbeddable {

    @Column(name = "fee_amount", precision = 12, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "fee_currency", nullable = false, length = 10)
    private String feeCurrency;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payment_terms", columnDefinition = "jsonb")
    private List<PaymentTerm> paymentTerms;

    @Enumerated(EnumType.STRING)
    @Column(name = "wht_type", nullable = false, length = 30)
    private WithholdingTaxType whtType;

    @Column(name = "wht_rate_percentage", precision = 5, scale = 2)
    private BigDecimal whtRatePercentage;

    @Column(name = "wht_tax_base", precision = 12, scale = 2)
    private BigDecimal whtTaxBase;

    @Column(name = "wht_withheld_amount", precision = 12, scale = 2)
    private BigDecimal whtWithheldAmount;

    @Column(name = "wht_exemption_reason")
    private String whtExemptionReason;
}
