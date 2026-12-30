package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La estancia o el reparto de habitaciones no pueden quedar así. El mensaje es para la promotora. */
public class InvalidRoomingListException extends BusinessRuleException {

    public InvalidRoomingListException(String message) {
        super("INVALID_ROOMING_LIST", message);
    }
}
