package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.usecase.ScanTicketCommand;
import com.gresk.modules.ticket.domain.model.Ticket;

public interface ScanTicketPort {
    Ticket execute(ScanTicketCommand command);
}
