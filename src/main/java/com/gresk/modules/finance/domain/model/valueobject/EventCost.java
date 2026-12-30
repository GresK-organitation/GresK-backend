package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.valueobject.Money;

/** Un coste de un concierto, ya en dinero y sin IVA. */
public record EventCost(CostSubcategory subcategory, Money amount, boolean variable) {}
