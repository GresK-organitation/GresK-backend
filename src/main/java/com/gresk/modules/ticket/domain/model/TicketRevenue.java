package com.gresk.modules.ticket.domain.model;

import com.gresk.modules.event.domain.model.Price;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Recaudación de un conjunto de entradas a partir de lo que se pagó por cada una, nunca
 * del precio actual del evento: la promotora puede cambiarlo en cualquier momento.
 */
public final class TicketRevenue {

    private TicketRevenue() {}

    /** Suma las entradas vendidas (ni canceladas ni pendientes de pago). {@code basePrice} solo cubre las que no guardaron su precio. */
    public static BigDecimal gross(Collection<Ticket> tickets, Price basePrice) {
        return tickets.stream()
                .filter(t -> t.getStatus().isSold())
                .map(t -> paid(t, basePrice))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal paid(Ticket ticket, Price basePrice) {
        if (ticket.getPricePaid() != null) return ticket.getPricePaid();
        return basePrice != null ? basePrice.amount() : BigDecimal.ZERO;
    }
}
