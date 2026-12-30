package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * La taquilla de un concierto.
 *
 * @param gross   lo que se pagó por cada entrada, con su IVA
 * @param vatRate el IVA que lleva dentro, en %
 */
public record BoxOffice(Money gross, BigDecimal vatRate, int ticketsSold) {

    /** Lo que de verdad ingresa la promotora: el IVA lo cobra para Hacienda. */
    public Money net() {
        return gross.withoutVat(vatRate);
    }

    public Money vat() {
        return gross.subtract(net());
    }
}
