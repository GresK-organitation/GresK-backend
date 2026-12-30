package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;

import java.math.BigDecimal;
import java.util.UUID;

public record SettlementAgreementResponse(UUID id, UUID linkedContractId, UUID linkedEventId, SettlementDealType dealType, BigDecimal guaranteedAmount,
                                          BigDecimal artistPercentage, BigDecimal revenueThreshold, PercentageBase percentageBase, String currency, BigDecimal contractFeeSnapshot,
                                          String artistNameSnapshot, SettlementAgreementStatus status) {}
