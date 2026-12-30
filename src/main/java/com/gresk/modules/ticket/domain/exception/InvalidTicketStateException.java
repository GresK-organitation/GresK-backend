package com.gresk.modules.ticket.domain.exception;

import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.shared.domain.exception.ConflictException;

/** El estado de la entrada no permite la operación. El código dice cuál es: {@code TICKET_CANCELLED}... */
public class InvalidTicketStateException extends ConflictException {

    public InvalidTicketStateException(TicketStatus current) {
        super("TICKET_" + current.name(), switch (current) {
            case PENDING_PAYMENT -> "El pago de esta entrada no se ha completado.";
            case PURCHASED -> "Esta entrada ya está pagada.";
            case USED -> "Esta entrada ya se ha usado.";
            case CANCELLED -> "Esta entrada está cancelada.";
        });
    }
}
