package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidLinkRequestException extends BusinessRuleException {

    public InvalidLinkRequestException() {
        super("INVALID_LINK_REQUEST", "Exactly one of showId or general=true is required");
    }
}
