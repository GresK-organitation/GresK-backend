package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Una liquidación con lo pactado en su acuerdo.
 *
 * @param guaranteedAmount    lo pactado; {@code null} si el acuerdo no garantiza nada
 * @param artistPayableAmount antes de retenciones y sin restar los anticipos
 * @param approvedAt          {@code null} mientras es un borrador
 */
public record SettlementResponse(UUID id, UUID settlementAgreementId, UUID linkedContractId, UUID linkedEventId, String artistName, SettlementStatus status,
                                 SettlementDealType dealType, String currency, BigDecimal guaranteedAmount, BigDecimal artistPercentage,
                                 BigDecimal revenueThreshold, BigDecimal grossBoxOffice, BigDecimal netBoxOffice, BigDecimal ticketingCommissionDeducted,
                                 BigDecimal guaranteedComponent, BigDecimal percentageComponent, BigDecimal artistPayableAmount, Instant calculatedAt,
                                 Instant approvedAt) {}
