package com.gresk.modules.ticket.infrastructure.payment;

import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Profile({"dev", "test", "default"})
public class StubPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(StubPaymentGateway.class);

    @PostConstruct
    public void init() {
        log.warn("StubPaymentGateway active — payments are simulated");
    }

    @Override
    public PaymentResult charge(TicketId ticketId, BigDecimal amount, String currency) {
        return new PaymentResult(true, UUID.randomUUID().toString());
    }
}
