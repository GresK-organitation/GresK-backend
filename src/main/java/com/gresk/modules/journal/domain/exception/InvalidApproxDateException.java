package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidApproxDateException extends BusinessRuleException {

    public InvalidApproxDateException(String message) {
        super("INVALID_APPROX_DATE", message);
    }
}
