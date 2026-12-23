package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InsufficientRoomAllotmentException extends BusinessRuleException {
    public InsufficientRoomAllotmentException(String message) {
        super("INSUFFICIENT_ROOM_ALLOTMENT", message);
    }
}
