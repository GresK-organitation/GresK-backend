package com.gresk.modules.finance.application.query;

import com.gresk.modules.finance.api.WithholdingKind;

import java.math.BigDecimal;

/** @param rate {@code null} para el tipo por defecto */
public record CalculateWithholdingQuery(BigDecimal taxBase, String currency, WithholdingKind kind, BigDecimal rate, String exemptionReason) {}
