package com.gresk.shared.domain.valueobject;

import com.gresk.shared.domain.exception.InvalidMoneyException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Un importe con su moneda ISO 4217. Siempre va en céntimos exactos (escala 2, {@code HALF_EVEN}): cada resultado se redondea al
 * calcularlo, así que lo que se suma es lo mismo que se guarda y se enseña. Nunca es negativo.
 */
public record Money(BigDecimal amount, String currency) {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final Pattern CURRENCY = Pattern.compile("[A-Z]{3}");

    public Money {
        if (amount == null) throw new InvalidMoneyException("Falta el importe.");
        if (currency == null || !CURRENCY.matcher(currency).matches()) {
            throw new InvalidMoneyException("La moneda tiene que ser un código como EUR.");
        }
        if (amount.signum() < 0) throw new InvalidMoneyException("El importe no puede ser negativo.");
        amount = round(amount);
    }

    /** El redondeo de todos los importes de la aplicación. */
    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(SCALE, ROUNDING);
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money multiply(int quantity) {
        return multiply(BigDecimal.valueOf(quantity));
    }

    public Money multiply(BigDecimal factor) {
        return new Money(amount.multiply(factor), currency);
    }

    /** @param rate de 0 a 100 */
    public Money percentage(BigDecimal rate) {
        return new Money(amount.multiply(rate).movePointLeft(2), currency);
    }

    /**
     * La parte sin IVA de un importe que ya lo lleva dentro.
     *
     * @param rate en %
     */
    public Money withoutVat(BigDecimal rate) {
        return new Money(amount.multiply(HUNDRED).divide(HUNDRED.add(rate), SCALE, ROUNDING), currency);
    }

    /** @throws InvalidMoneyException si el resultado sería negativo */
    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isGreaterThan(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount) > 0;
    }

    public static Money max(Money a, Money b) {
        return a.isGreaterThan(b) ? a : b;
    }

    public static Money min(Money a, Money b) {
        return a.isGreaterThan(b) ? b : a;
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new InvalidMoneyException("No se pueden mezclar importes en " + currency + " y en " + other.currency + ".");
        }
    }
}
