package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EventNotOnSaleException extends ConflictException {
    public EventNotOnSaleException(String message) {
        super("EVENT_NOT_ON_SALE", message);
    }
}
