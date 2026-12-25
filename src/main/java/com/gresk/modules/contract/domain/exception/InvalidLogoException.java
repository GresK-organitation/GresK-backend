package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El fichero no sirve como logo. El mensaje es para el usuario. */
public class InvalidLogoException extends BusinessRuleException {

    public InvalidLogoException(String message) {
        super("INVALID_CONTRACT_BRANDING", message);
    }
}
