package com.gresk.modules.ticket.infrastructure;



import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Profile("prod")
public class MockPaymentAdapter implements PaymentGateway {

    @Override
    public PaymentResult charge(TicketId ticketId, BigDecimal amount, String currency) {
        // Simulación: El pago siempre es exitoso a menos que el precio sea 0 o negativo
        if (amount.signum() <= 0) {
            return new PaymentResult(false, null);
        }

        return new PaymentResult(
                true,
                "mock_tx_" + UUID.randomUUID().toString().substring(0, 8)
        );
    }
}