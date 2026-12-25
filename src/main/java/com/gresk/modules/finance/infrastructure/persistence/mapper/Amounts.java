package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/** Importes que pueden faltar. */
final class Amounts {

    private Amounts() {}

    static Money toMoney(BigDecimal amount, String currency) {
        return amount == null ? null : Money.of(amount, currency);
    }

    static BigDecimal toAmount(Money money) {
        return money == null ? null : money.amount();
    }
}
