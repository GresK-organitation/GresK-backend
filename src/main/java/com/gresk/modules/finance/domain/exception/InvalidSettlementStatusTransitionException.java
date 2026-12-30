package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidSettlementStatusTransitionException extends BusinessRuleException {
    public InvalidSettlementStatusTransitionException(String message) {
        super("INVALID_SETTLEMENT_STATUS_TRANSITION", message);
    }
}
