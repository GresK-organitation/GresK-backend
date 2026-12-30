package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.CostType;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * @param budgetedAmount {@code null} si es solo un porcentaje de la taquilla
 * @param currency       {@code null} si no hay importe
 */
public record CostLineResponse(UUID id, CostType category, CostSubcategory subcategory, String description, BigDecimal budgetedAmount,
                               BigDecimal variablePercentage, String currency) {}
