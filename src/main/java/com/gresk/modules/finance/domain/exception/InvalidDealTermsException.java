package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidDealTermsException extends ValidationException {
    public InvalidDealTermsException(String message) {
        super("INVALID_DEAL_TERMS", message);
    }
}
