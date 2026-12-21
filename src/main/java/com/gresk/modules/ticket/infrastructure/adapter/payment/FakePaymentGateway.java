package com.gresk.modules.ticket.infrastructure.adapter.payment;

import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;

import java.math.BigDecimal;

/** Pasarela simulada: aprueba todos los cobros y no mueve dinero. */
public class FakePaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult charge(TicketId ticketId, BigDecimal amount, String currency) {
        return new PaymentResult(true, "fake_" + ticketId.value());
    }

    @Override
    public PaymentMode mode() {
        return PaymentMode.SIMULATED;
    }
}
