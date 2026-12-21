package com.gresk.modules.ticket.domain.port.out;

import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.TicketId;

import java.math.BigDecimal;

/** Pasarela de pago. */
public interface PaymentGateway {

    /** Cobra una entrada. {@code ticketId} identifica el cobro: repetirlo no debe cobrar dos veces. */
    PaymentResult charge(TicketId ticketId, BigDecimal amount, String currency);

    PaymentMode mode();
}
