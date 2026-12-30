package com.gresk.modules.ticket.application.usecase;

import com.gresk.shared.domain.id.TicketId;

import java.math.BigDecimal;

/** Entrada con la plaza ocupada y pendiente de cobrar {@code price}. */
public record ReservedTicket(TicketId id, BigDecimal price, String currency) {}
