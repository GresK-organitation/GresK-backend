package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class TooManyMediaItemsException extends BusinessRuleException {

    public TooManyMediaItemsException(String message) {
        super("TOO_MANY_MEDIA_ITEMS", message);
    }
}
