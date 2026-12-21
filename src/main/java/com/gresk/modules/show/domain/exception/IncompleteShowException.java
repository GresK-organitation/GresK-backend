package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class IncompleteShowException extends BusinessRuleException {
    public IncompleteShowException(String message) {
        super("INCOMPLETE_SHOW", message);
    }
}
