package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.exception.InvalidCostLineException;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * Un coste previsto. El fijo es un importe cerrado; el variable, un porcentaje de la taquilla o, si no lleva, un importe
 * estimado.
 *
 * @param budgetedAmount     sin IVA
 * @param variablePercentage de 0 a 100; si está, manda sobre el importe
 */
public record CostLine(CostLineId id, CostType category, CostSubcategory subcategory, String description, Money budgetedAmount,
                       BigDecimal variablePercentage) {

    public CostLine {
        if (category == null || subcategory == null) throw new InvalidCostLineException("Indica el tipo de coste.");
        if (category == CostType.FIXED && variablePercentage != null) {
            throw new InvalidCostLineException("Un coste fijo lleva un importe, no un porcentaje.");
        }
        if (budgetedAmount == null && variablePercentage == null) {
            throw new InvalidCostLineException("Indica un importe o un porcentaje.");
        }
        if (variablePercentage != null && !Percentages.isValid(variablePercentage)) {
            throw new InvalidCostLineException("El porcentaje tiene que estar entre 0 y 100.");
        }
    }

    /** Lo que cuesta con esa taquilla. */
    public EventCost resolve(BoxOffice boxOffice) {
        Money base = subcategory.isChargedOnTicketPrice() ? boxOffice.gross() : boxOffice.net();
        Money amount = variablePercentage == null ? budgetedAmount : base.percentage(variablePercentage);
        return new EventCost(subcategory, amount, category == CostType.VARIABLE);
    }
}
