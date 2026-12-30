package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El aspecto elegido no se puede usar. El mensaje es para el usuario. */
public class InvalidContractLayoutException extends BusinessRuleException {

    public InvalidContractLayoutException(String message) {
        super("INVALID_CONTRACT_LAYOUT", message);
    }
}
