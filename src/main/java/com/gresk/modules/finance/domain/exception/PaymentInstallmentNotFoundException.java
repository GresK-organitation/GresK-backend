package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class PaymentInstallmentNotFoundException extends NotFoundException {
    public PaymentInstallmentNotFoundException(String id) {
        super("PAYMENT_INSTALLMENT_NOT_FOUND", "Payment installment not found: " + id);
    }
}
