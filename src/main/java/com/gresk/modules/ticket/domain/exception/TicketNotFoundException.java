package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La entrada no existe o no es de quien pregunta: la respuesta no distingue los dos casos. */
public class TicketNotFoundException extends NotFoundException {

    public TicketNotFoundException() {
        super("TICKET_NOT_FOUND", "No encontramos esta entrada");
    }
}
