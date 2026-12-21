package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class DuplicateTicketException extends ConflictException {
    public DuplicateTicketException() {
        super("TICKET_ALREADY_PURCHASED", "Ya tienes una entrada para este concierto, o una compra en curso.");
    }
}
