package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class UnauthorizedTicketAccessException extends ForbiddenException {

    public UnauthorizedTicketAccessException(String message) {
        super("TICKET_FORBIDDEN", message);
    }
}
