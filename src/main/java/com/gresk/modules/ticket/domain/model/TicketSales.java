package com.gresk.modules.ticket.domain.model;

import java.math.BigDecimal;

/**
 * Entradas vendidas de un evento.
 *
 * @param paid     suma de lo pagado por cada una
 * @param unpriced las que no guardaron su precio
 * @param used     las que ya han entrado
 */
public record TicketSales(int sold, BigDecimal paid, int unpriced, int used) {}
