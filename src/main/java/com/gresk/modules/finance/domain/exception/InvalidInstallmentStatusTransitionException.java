package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidInstallmentStatusTransitionException extends BusinessRuleException {
    public InvalidInstallmentStatusTransitionException(String message) {
        super("INVALID_INSTALLMENT_STATUS_TRANSITION", message);
    }
}
