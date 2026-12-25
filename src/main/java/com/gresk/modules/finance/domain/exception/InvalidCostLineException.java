package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidCostLineException extends ValidationException {
    public InvalidCostLineException(String message) {
        super("INVALID_COST_LINE", message);
    }
}
