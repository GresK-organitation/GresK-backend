package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Cómo va el dinero de un concierto. No se guarda: se calcula cada vez.
 *
 * @param netRevenue la taquilla sin IVA: lo que cuenta para el resultado
 * @param netProfit lo que queda; negativo si se pierde dinero
 * @param costs     por tipo de gasto; suman {@code fixedCosts + variableCosts}
 */
public record ProfitAndLoss(BoxOffice boxOffice, Money netRevenue, Money fixedCosts, Money variableCosts, BigDecimal netProfit,
                            Map<CostSubcategory, Money> costs) {}
