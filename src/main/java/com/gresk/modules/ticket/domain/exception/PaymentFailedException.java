package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

public class PaymentFailedException extends DomainException {
    public PaymentFailedException() {
        super(ErrorCategory.PAYMENT_REQUIRED, "PAYMENT_FAILED", "No se ha podido cobrar la entrada. Inténtalo de nuevo.");
    }
}
