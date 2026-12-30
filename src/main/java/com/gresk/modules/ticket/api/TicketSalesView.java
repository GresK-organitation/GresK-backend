package com.gresk.modules.ticket.api;

import java.math.BigDecimal;

/**
 * Lo vendido de un evento, sin entradas canceladas ni pendientes de pago.
 *
 * @param paid     suma de lo que se pagó por cada entrada, nunca del precio actual del evento
 * @param unpriced entradas importadas que no guardaron su precio
 * @param used     las que ya se han escaneado en la puerta
 */
public record TicketSalesView(int sold, BigDecimal paid, int unpriced, int used) {

    public static final TicketSalesView NONE = new TicketSalesView(0, BigDecimal.ZERO, 0, 0);

    /** Recaudación bruta. {@code basePrice} solo cubre las entradas que no guardaron su precio. */
    public BigDecimal gross(BigDecimal basePrice) {
        return basePrice == null ? paid : paid.add(basePrice.multiply(BigDecimal.valueOf(unpriced)));
    }
}
