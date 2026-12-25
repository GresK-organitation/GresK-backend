package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidContractStatusTransitionException extends BusinessRuleException {
    public InvalidContractStatusTransitionException(String message) {
        super("INVALID_CONTRACT_STATUS_TRANSITION", message);
    }
}
