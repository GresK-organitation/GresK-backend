package com.gresk.modules.event.domain.model;

import com.gresk.shared.domain.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Precio de una entrada: mayor que cero, con dos decimales y su moneda ISO 4217. */
public record Price(BigDecimal amount, String currency) {

    public Price {
        if (currency == null || currency.isBlank()) throw new ValidationException("INVALID_PRICE", "El precio necesita una moneda.");
        if (amount == null || amount.signum() <= 0) throw new ValidationException("INVALID_PRICE", "El precio tiene que ser mayor que 0.");
        amount = amount.setScale(2, RoundingMode.HALF_EVEN);
    }
}
