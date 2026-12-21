package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.model.Ticket;

/** Compra terminada: la entrada y si el pago ha sido real o simulado. */
public record PurchasedTicket(Ticket ticket, PaymentMode paymentMode) {}
