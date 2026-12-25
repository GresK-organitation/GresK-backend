package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El contrato existe, pero todavía no se puede liquidar. */
public class LinkedContractNotEligibleException extends BusinessRuleException {
    public LinkedContractNotEligibleException(String message) {
        super("LINKED_CONTRACT_NOT_ELIGIBLE", message);
    }
}
