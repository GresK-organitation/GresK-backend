package com.gresk.modules.finance.domain.model.valueobject;

import java.math.BigDecimal;

/** Los porcentajes del módulo van de 0 a 100, no de 0 a 1. */
public final class Percentages {

    private static final BigDecimal MAX = BigDecimal.valueOf(100);

    private Percentages() {}

    public static boolean isValid(BigDecimal percentage) {
        return percentage != null && percentage.signum() >= 0 && percentage.compareTo(MAX) <= 0;
    }
}
