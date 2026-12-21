package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class PaymentFailedException extends DomainException {
    public PaymentFailedException() {
        super("PAYMENT_FAILED", "No se ha podido cobrar la entrada. Inténtalo de nuevo.");
    }
}
