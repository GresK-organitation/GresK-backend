package com.gresk.modules.finance.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** @param costLines en el orden en que se añadieron */
public record EventFinancialPlanResponse(UUID id, UUID linkedEventId, BigDecimal deviationThresholdPercentage, List<CostLineResponse> costLines) {}
