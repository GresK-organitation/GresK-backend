package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.WithholdingKind;

import java.math.BigDecimal;

/** @param netAmount lo que cobra el artista */
public record WithholdingResponse(WithholdingKind kind, BigDecimal ratePercentage, BigDecimal taxBaseAmount, BigDecimal withheldAmount,
                                  BigDecimal netAmount, String currency, String exemptionReason) {}
