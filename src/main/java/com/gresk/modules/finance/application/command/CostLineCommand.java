package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.CostType;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/** @param currency {@code null} para la del concierto; ninguna otra vale */
public record CostLineCommand(CostType category, CostSubcategory subcategory, String description, BigDecimal budgetedAmount,
                              BigDecimal variablePercentage, String currency) {

    public CostLine toLine(CostLineId id, String eventCurrency) {
        String resolved = Currencies.resolve(currency, eventCurrency);
        return new CostLine(id, category, subcategory, description, budgetedAmount == null ? null : Money.of(budgetedAmount, resolved), variablePercentage);
    }
}
