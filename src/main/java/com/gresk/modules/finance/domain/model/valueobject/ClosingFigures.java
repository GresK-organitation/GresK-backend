package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;

/** Los ingresos y los gastos que la promotora dio por buenos al cerrar la producción, sin IVA. */
public record ClosingFigures(Money revenue, Money costs) {}
