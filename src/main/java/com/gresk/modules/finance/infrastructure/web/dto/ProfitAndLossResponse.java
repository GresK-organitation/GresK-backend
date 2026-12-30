package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @param grossRevenue  la taquilla con su IVA
 * @param ticketVatRate en %
 * @param netRevenue    la taquilla sin IVA, que es lo que cuenta para el resultado
 * @param netProfit     negativo si se pierde dinero
 */
public record ProfitAndLossResponse(BigDecimal grossRevenue, BigDecimal ticketVatRate, BigDecimal netRevenue, BigDecimal totalFixedCosts, BigDecimal totalVariableCosts, BigDecimal netProfit,
                                    String currency, Map<CostSubcategory, BigDecimal> costBreakdown, int ticketsSold) {}
