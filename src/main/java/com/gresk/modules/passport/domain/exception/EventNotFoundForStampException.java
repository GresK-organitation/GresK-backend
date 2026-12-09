package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class EventNotFoundForStampException extends DomainException {
    public EventNotFoundForStampException(String message) { super(message); }
}
