package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;

/** La moneda de cada importe. Todo lo de un concierto va en la suya. */
public final class Currencies {

    private static final String DEFAULT = "EUR";

    private Currencies() {}

    /** Euros si no se sabe. */
    public static String orDefault(String currency) {
        return currency == null ? DEFAULT : currency;
    }

    /**
     * @param requested {@code null} para la esperada
     * @throws FinanceCurrencyMismatchException si se pide una distinta de la esperada
     */
    public static String resolve(String requested, String expected) {
        String currency = orDefault(expected);
        if (requested != null && !requested.equals(currency)) throw new FinanceCurrencyMismatchException(currency, requested);
        return currency;
    }
}
