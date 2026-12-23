package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidRoomingListException extends BusinessRuleException {
    public InvalidRoomingListException(String message) {
        super("INVALID_ROOMING_LIST", message);
    }
}
