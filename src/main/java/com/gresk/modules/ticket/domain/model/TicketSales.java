package com.gresk.modules.ticket.domain.model;

import java.math.BigDecimal;

/**
 * Entradas vendidas de un evento.
 *
 * @param paid     suma de lo pagado por cada una
 * @param unpriced las que no guardaron su precio
 */
public record TicketSales(int sold, BigDecimal paid, int unpriced) {}
