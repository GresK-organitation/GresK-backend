package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class LinkedContractNotEligibleException extends BusinessRuleException {
    public LinkedContractNotEligibleException(String message) {
        super("LINKED_CONTRACT_NOT_ELIGIBLE", message);
    }
}
