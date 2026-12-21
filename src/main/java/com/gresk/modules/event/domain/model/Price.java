package com.gresk.modules.event.domain.model;

import com.gresk.shared.domain.exception.ValidationException;
import java.math.BigDecimal;
import java.util.Objects;

public record Price(BigDecimal amount, String currency) {

    public Price {
        Objects.requireNonNull(amount, "Price amount must not be null");
        Objects.requireNonNull(currency, "Price currency must not be null");
        if (currency.isBlank()) {
            throw new ValidationException("INVALID_PRICE", "Price currency must not be blank");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("INVALID_PRICE", "Price amount must be greater than 0");
        }
    }

    public static Price of(double amount) {
        return new Price(BigDecimal.valueOf(amount), "EUR");
    }
}
