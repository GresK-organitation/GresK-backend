package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidFinancialPlanException extends ValidationException {
    public InvalidFinancialPlanException(String message) {
        super("INVALID_FINANCIAL_PLAN", message);
    }
}
