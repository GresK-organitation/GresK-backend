package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @param grossRevenue   la taquilla con su IVA
 * @param ticketVatRate  en %
 * @param netRevenue     la taquilla sin IVA
 * @param invoicedIncome lo facturado aparte de las entradas, sin IVA y con lo rectificado ya descontado
 * @param totalIncome    lo que cuenta para el resultado: taquilla sin IVA y facturas o, en una producción cerrada, los ingresos del cierre
 * @param netProfit      negativo si se pierde dinero
 * @param closed         si son las cifras del cierre de la producción, que ya no cambian
 */
public record ProfitAndLossResponse(BigDecimal grossRevenue, BigDecimal ticketVatRate, BigDecimal netRevenue, BigDecimal invoicedIncome,
                                    BigDecimal totalIncome, BigDecimal totalFixedCosts, BigDecimal totalVariableCosts, BigDecimal netProfit,
                                    String currency, Map<CostSubcategory, BigDecimal> costBreakdown, int ticketsSold, boolean closed) {}
