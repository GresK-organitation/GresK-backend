package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.util.Map;

/** @param netProfit negativo si se pierde dinero */
public record ProfitAndLossResponse(BigDecimal grossRevenue, BigDecimal totalFixedCosts, BigDecimal totalVariableCosts, BigDecimal netProfit,
                                    String currency, Map<CostSubcategory, BigDecimal> costBreakdown, int ticketsSold) {}
