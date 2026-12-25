package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.command.ScanTicketCommand;
import com.gresk.modules.ticket.domain.model.Ticket;

/** Valida una entrada en la puerta de un evento propio. */
public interface ScanTicketUseCase {

    Ticket execute(ScanTicketCommand command);
}
