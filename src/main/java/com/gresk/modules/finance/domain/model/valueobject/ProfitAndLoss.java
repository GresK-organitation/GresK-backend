package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Cómo va el dinero de un concierto. No se guarda: se calcula cada vez.
 *
 * @param invoicedIncome lo facturado aparte de las entradas, sin IVA
 * @param income    lo que entra: la taquilla sin IVA y lo facturado o, si la producción está cerrada, los ingresos del cierre
 * @param netProfit lo que queda; negativo si se pierde dinero
 * @param costs     por tipo de gasto; suman {@code fixedCosts + variableCosts}
 * @param closed    si son las cifras del cierre, que ya no cambian
 */
public record ProfitAndLoss(BoxOffice boxOffice, Money invoicedIncome, Money income, Money fixedCosts, Money variableCosts, BigDecimal netProfit,
                            Map<CostSubcategory, Money> costs, boolean closed) {}
