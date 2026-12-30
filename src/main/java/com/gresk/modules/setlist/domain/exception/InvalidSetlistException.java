package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidSetlistException extends BusinessRuleException {
    public InvalidSetlistException(String message) {
        super("INVALID_SETLIST", message);
    }
}
