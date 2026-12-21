package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.domain.model.TicketId;

import java.math.BigDecimal;

/** Entrada con la plaza ocupada y pendiente de cobrar {@code price}. */
public record ReservedTicket(TicketId id, BigDecimal price, String currency) {}
