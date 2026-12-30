package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class TicketAlreadyUsedException extends ConflictException {
    public TicketAlreadyUsedException() {
        super("TICKET_ALREADY_USED", "Esta entrada ya se ha usado.");
    }
}
